#!/usr/bin/env python3
"""Fabrique tous les sons de Jeu4X par synthèse, de façon reproductible.

Aucun échantillon extérieur : chaque son naît ici, d'oscillateurs, de bruit filtré
et d'une corde pincée simulée. Même script, même graine, mêmes fichiers.

Dépendances (poste de fabrication seulement, pas le jeu) : numpy, scipy,
pyloudnorm, et ffmpeg avec libvorbis.

Usage : python3 audio/outils/fabrique_sons.py
Sortie : audio/sons/*.ogg, audio/musique/*.ogg, et le relevé audio/outils/releve.json.
"""

import json
import subprocess
import tempfile
from pathlib import Path

import numpy as np
import pyloudnorm
from scipy.io import wavfile
from scipy.signal import butter, fftconvolve, sosfilt

SR = 44100
ROOT = Path(__file__).resolve().parents[1]
SEED = 4242

# Cibles de volume (LUFS intégrés) : bruitages plus présents que la musique de fond.
LUFS_SFX = -18.0
LUFS_MUSIC = -23.0
PEAK_MAX = 10 ** (-1.0 / 20)  # -1 dBFS


# ---------------------------------------------------------------------------
# Briques de synthèse
# ---------------------------------------------------------------------------

def t_axis(dur):
    return np.arange(int(dur * SR)) / SR


def midi_hz(m):
    return 440.0 * 2 ** ((m - 69) / 12)


def exp_env(dur, decay, attack=0.002):
    """Enveloppe : attaque linéaire courte puis décroissance exponentielle."""
    t = t_axis(dur)
    env = np.exp(-t / decay)
    na = max(1, int(attack * SR))
    env[:na] *= np.linspace(0, 1, na)
    return env


def fade_out(x, dur=0.01):
    n = min(len(x), int(dur * SR))
    if n > 0:
        x[-n:] *= np.linspace(1, 0, n)
    return x


def lowpass(x, f, order=2):
    return sosfilt(butter(order, f, "low", fs=SR, output="sos"), x)


def highpass(x, f, order=2):
    return sosfilt(butter(order, f, "high", fs=SR, output="sos"), x)


def bandpass(x, lo, hi, order=2):
    return sosfilt(butter(order, [lo, hi], "band", fs=SR, output="sos"), x)


def wood(freq, dur=0.5, decay=0.12, bright=1.0):
    """Lame de bois frappée : partiels inharmoniques à décroissance rapide."""
    t = t_axis(dur)
    out = np.zeros_like(t)
    for ratio, amp, dec in ((1.0, 1.0, 1.0), (3.93, 0.35 * bright, 0.35), (9.2, 0.12 * bright, 0.15)):
        if freq * ratio < SR / 2.2:
            out += amp * np.sin(2 * np.pi * freq * ratio * t) * np.exp(-t / (decay * dec))
    na = int(0.001 * SR)
    out[:na] *= np.linspace(0, 1, na)
    return fade_out(out)


def bell(freq, dur=1.5, decay=0.5, ratio=3.5, index=2.0):
    """Cloche douce en modulation de fréquence."""
    t = t_axis(dur)
    mod_env = np.exp(-t / (decay * 0.4))
    mod = index * mod_env * np.sin(2 * np.pi * freq * ratio * t)
    out = np.sin(2 * np.pi * freq * t + mod) * exp_env(dur, decay, 0.003)
    return fade_out(out)


def pluck(freq, dur=1.0, damp=0.996, rng=None, tone=0.5):
    """Corde pincée (Karplus-Strong), calculée par tranches d'une période."""
    rng = rng or np.random.default_rng(SEED)
    n = int(dur * SR)
    period = max(2, int(round(SR / freq)))
    y = np.zeros(n + period + 1)
    burst = rng.uniform(-1, 1, period + 1)
    burst = lowpass(burst, 2000 + 6000 * tone)
    y[: period + 1] = burst
    s = period + 1
    while s < len(y):
        e = min(s + period, len(y))
        k = e - s
        y[s:e] = damp * 0.5 * (y[s - period:s - period + k] + y[s - period - 1:s - period - 1 + k])
        s = e
    out = y[period + 1: period + 1 + n]
    out = out / (np.max(np.abs(out)) + 1e-9)
    return fade_out(out)


def pad(freqs, dur, attack=0.6, release=0.8, cutoff=1800, rng=None):
    """Nappe : dents de scie désaccordées, filtrées, entrée et sortie lentes."""
    rng = rng or np.random.default_rng(SEED)
    t = t_axis(dur)
    out = np.zeros_like(t)
    for f in freqs:
        for det in (-0.004, 0.0, 0.0045):
            ph = rng.uniform(0, 1)
            saw = 2 * ((f * (1 + det) * t + ph) % 1.0) - 1
            out += saw
    out = lowpass(out, cutoff, order=2)
    env = np.ones_like(t)
    na, nr = int(attack * SR), int(release * SR)
    env[:na] = np.linspace(0, 1, na) ** 1.5
    env[-nr:] *= np.linspace(1, 0, nr) ** 1.5
    return out * env / (3 * len(freqs))


def bass(freq, dur, decay=0.6):
    t = t_axis(dur)
    tone = np.sin(2 * np.pi * freq * t) + 0.25 * np.sin(2 * np.pi * 2 * freq * t)
    return fade_out(tone * exp_env(dur, decay, 0.004), 0.03)


def noise(dur, rng):
    return rng.uniform(-1, 1, int(dur * SR))


def thump(f0=110, f1=45, dur=0.25, decay=0.08):
    """Coup sourd : sinus dont la hauteur tombe vite."""
    t = t_axis(dur)
    f = f1 + (f0 - f1) * np.exp(-t / 0.03)
    ph = 2 * np.pi * np.cumsum(f) / SR
    return fade_out(np.sin(ph) * exp_env(dur, decay, 0.001))


def sweep_noise(dur, f_start, f_end, rng, q=0.35):
    """Souffle : bruit filtré dont la bande glisse (traité par petits blocs)."""
    x = noise(dur, rng)
    out = np.zeros_like(x)
    block = 512
    nb = int(np.ceil(len(x) / block))
    for i in range(nb):
        a, b = i * block, min((i + 1) * block, len(x))
        fc = f_start * (f_end / f_start) ** (i / max(1, nb - 1))
        lo, hi = fc * (1 - q), min(fc * (1 + q), SR / 2.3)
        seg = bandpass(x[max(0, a - 2048):b], lo, hi)[-(b - a):]
        out[a:b] = seg
    return out


def place(buf, x, at, gain=1.0):
    """Ajoute x dans buf à l'instant `at` (secondes), en agrandissant si besoin."""
    i = int(at * SR)
    if i + len(x) > len(buf):
        buf = np.concatenate([buf, np.zeros(i + len(x) - len(buf))])
    buf[i:i + len(x)] += gain * x
    return buf


def reverb_ir(dur=2.0, decay=0.6, rng=None, stereo=True):
    rng = rng or np.random.default_rng(SEED + 1)
    t = t_axis(dur)
    chans = []
    for _ in range(2 if stereo else 1):
        ir = rng.normal(0, 1, len(t)) * np.exp(-t / decay)
        ir = lowpass(ir, 5000)
        ir[: int(0.012 * SR)] = 0  # petit retard initial
        chans.append(ir / np.sqrt(np.sum(ir ** 2)))
    return chans


def add_reverb_mono(x, wet=0.2, dur=1.2, decay=0.35):
    ir = reverb_ir(dur, decay, stereo=False)[0]
    tail = fftconvolve(x, ir)
    out = np.zeros(len(tail))
    out[: len(x)] += x
    return out + wet * tail


# ---------------------------------------------------------------------------
# Normalisation et écriture
# ---------------------------------------------------------------------------

def loudness(x):
    meter = pyloudnorm.Meter(SR)
    data = x.T if x.ndim == 2 else x
    # Les sons très courts sont prolongés de silence pour que la mesure soit possible.
    minlen = int(0.45 * SR)
    if data.shape[0] < minlen:
        pad_shape = (minlen - data.shape[0],) + data.shape[1:]
        data = np.concatenate([data, np.zeros(pad_shape)])
    return meter.integrated_loudness(data)


def trim_tail(x, thresh_db=-48):
    """Coupe le silence de fin (sons ponctuels seulement)."""
    a = np.abs(x) if x.ndim == 1 else np.max(np.abs(x), axis=0)
    lim = np.max(a) * 10 ** (thresh_db / 20)
    idx = np.nonzero(a > lim)[0]
    end = min(len(a), (idx[-1] if len(idx) else len(a)) + int(0.02 * SR))
    y = x[..., :end].copy()
    return fade_out(y, 0.02) if y.ndim == 1 else np.stack([fade_out(c, 0.02) for c in y])


def normalize(x, target):
    lufs = loudness(x)
    g = 10 ** ((target - lufs) / 20)
    y = x * g
    peak = np.max(np.abs(y))
    if peak > PEAK_MAX:
        y = y * (PEAK_MAX / peak)
    return y


def write_ogg(x, path, quality):
    path.parent.mkdir(parents=True, exist_ok=True)
    data = x.T if x.ndim == 2 else x
    with tempfile.TemporaryDirectory() as tmp:
        wav = Path(tmp) / "s.wav"
        wavfile.write(wav, SR, (np.clip(data, -1, 1) * 32767).astype(np.int16))
        subprocess.run(
            ["ffmpeg", "-loglevel", "error", "-y", "-i", str(wav), "-map_metadata", "-1",
             "-c:a", "libvorbis", "-q:a", str(quality), "-fflags", "+bitexact",
             "-flags:a", "+bitexact", str(path)],
            check=True,
        )


# ---------------------------------------------------------------------------
# Bruitages
# ---------------------------------------------------------------------------
# Hauteurs autour de ré (D) : la tonalité commune du jeu, partagée avec la musique.
D4, E4, Fs4, G4, A4, B4 = 62, 64, 66, 67, 69, 71
D5, E5, Fs5, G5, A5, B5, D6 = 74, 76, 78, 79, 81, 83, 86


def sfx_bouton(rng):
    x = wood(midi_hz(A5), 0.12, 0.03, bright=0.6)
    click = highpass(noise(0.004, rng), 3000) * 0.3
    x = place(x, click, 0)
    return x


def sfx_bouton_retour(rng):
    return wood(midi_hz(E5), 0.12, 0.03, bright=0.5)


def sfx_bouton_refus(rng):
    x = np.zeros(1)
    for i, m in enumerate((B4 - 1, B4 - 2)):  # deux petits coups graves et serrés
        x = place(x, wood(midi_hz(m - 12), 0.12, 0.04, bright=0.3), i * 0.08)
    return x


def sfx_unite_selection(rng):
    x = np.zeros(1)
    x = place(x, wood(midi_hz(D5), 0.2, 0.05), 0)
    x = place(x, wood(midi_hz(A5), 0.25, 0.06), 0.06, 0.8)
    return x


def sfx_unite_deplacement(rng):
    x = np.zeros(1)
    for i in range(3):
        step = lowpass(noise(0.07, rng), 700) * exp_env(0.07, 0.018)
        step += 0.6 * thump(160 - i * 8, 80, 0.07, 0.02)
        x = place(x, step, i * 0.11, 0.9 - 0.1 * i)
    x = place(x, wood(midi_hz(D5), 0.15, 0.03, bright=0.3), 0.33, 0.25)
    return x


def sfx_unite_attaque(rng):
    x = np.zeros(1)
    whoosh = sweep_noise(0.18, 400, 3000, rng) * np.hanning(int(0.18 * SR)) ** 0.8
    x = place(x, whoosh, 0, 0.8)
    hit = thump(150, 55, 0.25, 0.06)
    clack = bandpass(noise(0.05, rng), 1200, 3500) * exp_env(0.05, 0.01)
    x = place(x, hit, 0.16)
    x = place(x, clack, 0.16, 0.7)
    x = place(x, wood(midi_hz(D4), 0.2, 0.05, bright=0.5), 0.16, 0.4)
    return x


def sfx_unite_degats(rng):
    x = np.zeros(1)
    x = place(x, thump(120, 50, 0.22, 0.05), 0)
    t = t_axis(0.22)
    blip = np.sin(2 * np.pi * np.cumsum(520 * np.exp(-t / 0.08) + 180) / SR) * exp_env(0.22, 0.07)
    x = place(x, blip, 0.01, 0.35)
    x = place(x, bandpass(noise(0.08, rng), 600, 2500) * exp_env(0.08, 0.02), 0, 0.4)
    return x


def sfx_unite_detruite(rng):
    x = np.zeros(1)
    x = place(x, thump(110, 38, 0.5, 0.12), 0)
    crumble = lowpass(noise(0.6, rng), 1400) * exp_env(0.6, 0.15)
    grains = (rng.uniform(0, 1, len(crumble)) > 0.997).astype(float)
    crumble += lowpass(grains, 3000) * exp_env(0.6, 0.2) * 3
    x = place(x, crumble, 0.02, 0.6)
    for i, m in enumerate((A4, F_ := 65, D4)):  # descente mineure
        x = place(x, wood(midi_hz(m), 0.35, 0.09, bright=0.6), 0.12 + i * 0.12, 0.45)
    return add_reverb_mono(x, 0.12)


def sfx_ville_prise(rng):
    x = np.zeros(1)
    seq = ((D5, 0.0), (Fs5, 0.11), (A5, 0.22), (D6, 0.36))
    for m, at in seq:
        x = place(x, wood(midi_hz(m), 0.5, 0.12), at, 0.7)
        x = place(x, bell(midi_hz(m), 1.0, 0.4, ratio=2.0, index=1.2), at, 0.35)
    x = place(x, bass(midi_hz(D4 - 24), 1.0, 0.45), 0.36, 0.8)
    x = place(x, thump(100, 50, 0.3, 0.08), 0.36, 0.5)
    return add_reverb_mono(x, 0.2)


def sfx_village_pris(rng):
    x = np.zeros(1)
    for m, at in ((A4, 0.0), (D5, 0.1)):
        x = place(x, wood(midi_hz(m), 0.4, 0.1), at, 0.8)
        x = place(x, bell(midi_hz(m + 12), 0.6, 0.25, ratio=2.0, index=0.8), at, 0.2)
    return add_reverb_mono(x, 0.15)


def sfx_construction(rng):
    x = np.zeros(1)
    for i, f in enumerate((900, 980, 930)):
        knock = bandpass(noise(0.06, rng), f * 0.7, f * 1.4) * exp_env(0.06, 0.012)
        knock += 0.5 * np.sin(2 * np.pi * f * t_axis(0.06)) * exp_env(0.06, 0.015)
        x = place(x, knock, i * 0.13, 0.9)
    x = place(x, bell(midi_hz(A5), 0.9, 0.3, ratio=3.0, index=1.0), 0.42, 0.5)
    return add_reverb_mono(x, 0.12)


def sfx_ville_grandit(rng):
    x = np.zeros(1)
    for i, m in enumerate((D5, E5, Fs5, A5, B5, D6)):
        x = place(x, pluck(midi_hz(m), 0.8, 0.995, rng, 0.6), i * 0.07, 0.4)
        x = place(x, bell(midi_hz(m + 12), 0.6, 0.2, ratio=2.0, index=0.6), i * 0.07, 0.12)
    return add_reverb_mono(x, 0.25)


def sfx_ruine_decouverte(rng):
    x = np.zeros(1)
    x = place(x, bell(midi_hz(A4), 2.0, 0.7, ratio=1.4, index=2.5), 0, 0.6)
    x = place(x, bell(midi_hz(E5), 1.8, 0.6, ratio=1.4, index=2.0), 0.25, 0.45)
    shimmer = highpass(noise(1.0, rng), 5000) * exp_env(1.0, 0.25, 0.2) * 0.15
    x = place(x, shimmer, 0.2)
    for i, m in enumerate((B5, D6, E5 + 12)):
        x = place(x, bell(midi_hz(m), 0.6, 0.18, ratio=2.0, index=0.5), 0.5 + i * 0.09, 0.15)
    return add_reverb_mono(x, 0.35, 1.6, 0.5)


def sfx_recherche(rng):
    """Une évolution est apprise : petite montée en cloches et cordes, plus claire que la croissance."""
    x = np.zeros(1)
    for i, m in enumerate((A4, D5, Fs5, A5)):
        x = place(x, bell(midi_hz(m + 12), 0.9, 0.3, ratio=3.0, index=1.1), i * 0.06, 0.3)
        x = place(x, pluck(midi_hz(m), 0.7, 0.994, rng, 0.5), i * 0.06, 0.3)
    x = place(x, wood(midi_hz(D6), 0.5, 0.12), 0.3, 0.5)
    return add_reverb_mono(x, 0.25)


def sfx_fin_tour(rng):
    x = np.zeros(1)
    x = place(x, bell(midi_hz(A5), 0.9, 0.3, ratio=2.0, index=0.9), 0, 0.5)
    x = place(x, bell(midi_hz(D5), 1.1, 0.4, ratio=2.0, index=0.9), 0.16, 0.6)
    x = place(x, wood(midi_hz(D4), 0.3, 0.08, bright=0.4), 0.16, 0.3)
    return add_reverb_mono(x, 0.2)


def sfx_victoire(rng):
    x = np.zeros(1)
    beat = 0.19
    melody = ((D5, 0), (Fs5, 1), (A5, 2), (D6, 3), (B5, 4.5), (D6, 5), (E5 + 12, 6))
    for m, b in melody:
        x = place(x, wood(midi_hz(m), 0.6, 0.15), b * beat, 0.6)
        x = place(x, pluck(midi_hz(m), 0.9, 0.996, rng, 0.7), b * beat, 0.3)
    final = 6 * beat
    x = place(x, pad([midi_hz(n) for n in (D4, Fs4, A4, D5)], 2.2, 0.05, 1.4, 2200, rng), final, 0.8)
    x = place(x, bass(midi_hz(D4 - 24), 2.0, 0.8), final, 0.9)
    x = place(x, bass(midi_hz(A4 - 24), 0.5, 0.3), 3 * beat, 0.6)
    for b in (0, 3, 6):
        x = place(x, thump(110, 50, 0.3, 0.08), b * beat, 0.5)
    x = place(x, bell(midi_hz(A5 + 12), 2.0, 0.7, ratio=2.0, index=0.7), final, 0.2)
    return add_reverb_mono(x, 0.25, 1.6, 0.5)


def sfx_defaite(rng):
    x = np.zeros(1)
    beat = 0.32
    for m, b in ((A4, 0), (F_ := 65, 1), (E4, 2), (D4, 3)):
        x = place(x, wood(midi_hz(m), 0.8, 0.22, bright=0.4), b * beat, 0.6)
    x = place(x, pad([midi_hz(n) for n in (D4 - 12, 65 - 12, A4 - 12)], 2.4, 0.3, 1.5, 900, rng), 0.0, 0.7)
    x = place(x, bass(midi_hz(D4 - 24), 1.8, 0.9), 3 * beat, 0.8)
    return add_reverb_mono(x, 0.3, 1.6, 0.5)


SFX = {
    "bouton": (sfx_bouton, "Toucher un bouton ou un élément de menu", 0.5),
    "bouton_retour": (sfx_bouton_retour, "Retour, fermer un panneau", 0.5),
    "bouton_refus": (sfx_bouton_refus, "Action impossible (case hors de portée, pas assez d'étoiles…)", 0.6),
    "unite_selection": (sfx_unite_selection, "Choisir une unité", 0.7),
    "unite_deplacement": (sfx_unite_deplacement, "Une unité se déplace", 0.6),
    "unite_attaque": (sfx_unite_attaque, "Une unité attaque", 0.8),
    "unite_degats": (sfx_unite_degats, "Une unité reçoit des dégâts", 0.8),
    "unite_detruite": (sfx_unite_detruite, "Une unité est détruite", 0.85),
    "ville_prise": (sfx_ville_prise, "Prendre une ville", 0.9),
    "village_pris": (sfx_village_pris, "Prendre un village", 0.8),
    "construction": (sfx_construction, "Construire (bâtiment, amélioration de case, unité formée)", 0.7),
    "ville_grandit": (sfx_ville_grandit, "Une ville grandit d'un niveau", 0.8),
    "ruine_decouverte": (sfx_ruine_decouverte, "Découvrir une ruine", 0.8),
    "recherche": (sfx_recherche, "Une évolution (recherche) est apprise", 0.75),
    "fin_tour": (sfx_fin_tour, "Fin du tour (on passe la main)", 0.7),
    "victoire": (sfx_victoire, "Victoire, à l'ouverture du résumé de fin", 1.0),
    "defaite": (sfx_defaite, "Défaite, à l'ouverture du résumé de fin", 1.0),
}


# ---------------------------------------------------------------------------
# Musique : boucles sans couture
# ---------------------------------------------------------------------------

SCALE_D_MAJOR = [0, 2, 4, 5, 7, 9, 11]
SCALE_D_DORIAN = [0, 2, 3, 5, 7, 9, 10]


def chord_notes(root, quality):
    third = 3 if quality == "m" else 4
    return [root, root + third, root + 7]


def scale_notes(tonic, scale, lo, hi):
    return [m for m in range(lo, hi + 1) if (m - tonic) % 12 in scale]


def compose_melody(rng, chords, bar_len, scale, tonic, lo, hi, density):
    """Mélodie tirée au sort (graine fixe) : pas conjoints, notes de l'accord sur les temps forts."""
    notes_ok = scale_notes(tonic, scale, lo, hi)
    rhythms = [
        [0, 1, 2, 3], [0, 1.5, 2, 3], [0, 2, 2.5, 3], [0, 0.5, 1, 2], [0, 3], [0, 1, 1.5, 2.5, 3],
    ]
    events = []
    cur = notes_ok[len(notes_ok) // 2]
    for bi, (root, q) in enumerate(chords):
        tones = [n for n in notes_ok if (n - root) % 12 in [(c - root) % 12 for c in chord_notes(root, q)]]
        if rng.uniform() > density:
            continue  # mesure de respiration
        rh = rhythms[rng.integers(len(rhythms))]
        for k, beat in enumerate(rh):
            if beat in (0, 2) and tones:
                cur = min(tones, key=lambda n: abs(n - cur) + rng.uniform(0, 2))
            else:
                i = notes_ok.index(min(notes_ok, key=lambda n: abs(n - cur)))
                i = int(np.clip(i + rng.choice([-2, -1, -1, 1, 1, 2]), 0, len(notes_ok) - 1))
                cur = notes_ok[i]
            nxt = rh[k + 1] if k + 1 < len(rh) else 4
            events.append((bi * bar_len + beat * bar_len / 4, cur, (nxt - beat) * bar_len / 4))
    return events


class Mix:
    """Table de mixage stéréo, avec un envoi vers une réverbération commune."""

    def __init__(self, length):
        self.length = length
        self.n = int(length * SR)
        self.dry = np.zeros((2, self.n + 6 * SR))
        self.send = np.zeros((2, self.n + 6 * SR))

    def add(self, x, at, gain=1.0, pan=0.0, rev=0.2):
        i = int(at * SR)
        x = x[: self.dry.shape[1] - i]
        lg, rg = np.cos((pan + 1) * np.pi / 4), np.sin((pan + 1) * np.pi / 4)
        for c, g in ((0, lg), (1, rg)):
            self.dry[c, i:i + len(x)] += gain * g * x
            self.send[c, i:i + len(x)] += gain * g * rev * x

    def render(self, rev_decay=0.7):
        irs = reverb_ir(2.5, rev_decay)
        out = self.dry.copy()
        for c in range(2):
            wet = fftconvolve(self.send[c], irs[c])[: out.shape[1]]
            out[c] += wet
        # Boucle sans couture : ce qui dépasse la fin est replié sur le début.
        loop = out[:, : self.n].copy()
        tail = out[:, self.n:]
        loop[:, : tail.shape[1]] += tail[:, : self.n]
        return loop


def music_track(name, rng):
    if name == "musique_accueil":
        bpm, tonic, scale = 84, 62, SCALE_D_MAJOR
        prog = [(62, ""), (60, ""), (67, ""), (62, ""), (59, "m"), (67, ""), (69, ""), (69, "")]
        bars, density, perc = 16, 0.75, False
    elif name == "musique_partie":
        bpm, tonic, scale = 96, 62, SCALE_D_DORIAN
        prog = [(62, "m"), (60, ""), (67, ""), (62, "m"), (65, ""), (60, ""), (67, ""), (69, "m")]
        bars, density, perc = 32, 0.6, True
    else:  # musique_fin
        bpm, tonic, scale = 72, 62, SCALE_D_MAJOR
        prog = [(67, ""), (62, ""), (64, "m"), (60, "")]
        bars, density, perc = 8, 0.5, False

    bar_len = 4 * 60 / bpm
    chords = [prog[i % len(prog)] for i in range(bars)]
    mix = Mix(bars * bar_len)

    # Nappe : un accord par mesure, voix serrées autour de ré 4.
    for bi, (root, q) in enumerate(chords):
        voicing = [((n - 57) % 12) + 57 for n in chord_notes(root, q)]
        mix.add(pad([midi_hz(n) for n in voicing], bar_len + 0.6, 0.5, 0.7, 1400, rng),
                bi * bar_len, 0.55, pan=0.0, rev=0.5)

    # Basse : fondamentale sur le premier temps, quinte sur le troisième.
    for bi, (root, q) in enumerate(chords):
        r = ((root - 38) % 12) + 38
        mix.add(bass(midi_hz(r), bar_len * 0.5, 0.5), bi * bar_len, 0.6, rev=0.05)
        if name != "musique_fin":
            mix.add(bass(midi_hz(r + 7 if r + 7 < 52 else r - 5), bar_len * 0.5, 0.4),
                    bi * bar_len + bar_len / 2, 0.4, rev=0.05)

    # Arpège en corde pincée, en croches, tenu discret.
    if name != "musique_fin":
        for bi, (root, q) in enumerate(chords):
            tones = [((n - 62) % 12) + 62 for n in chord_notes(root, q)]
            tones = sorted(tones) + [sorted(tones)[0] + 12]
            pattern = [0, 1, 2, 3, 2, 1, 2, 1] if bi % 4 != 3 else [0, 2, 3, 2, 1, 2, 3, 1]
            for k, p in enumerate(pattern):
                vel = 0.32 if k % 2 == 0 else 0.22
                mix.add(pluck(midi_hz(tones[p]), 0.7, 0.993, rng, 0.4),
                        bi * bar_len + k * bar_len / 8, vel, pan=0.35, rev=0.3)

    # Mélodie au bois, entrée après la première phrase.
    events = compose_melody(rng, chords, bar_len, scale, tonic, 69, 86, density)
    start = 0 if name == "musique_fin" else 4 * bar_len
    for at, m, dur in events:
        if at < start:
            continue
        mix.add(wood(midi_hz(m), min(1.2, dur + 0.4), 0.18 + 0.1 * dur),
                at, 0.45, pan=-0.3, rev=0.35)
        if name == "musique_fin":
            mix.add(bell(midi_hz(m), 1.5, 0.5, ratio=2.0, index=0.6), at, 0.15, pan=-0.2, rev=0.6)

    # Percussions légères de la partie : grosse caisse feutrée et hochet.
    if perc:
        for bi in range(bars):
            if bi < 2:
                continue
            for beat in (0, 2):
                mix.add(thump(90, 45, 0.3, 0.09), bi * bar_len + beat * bar_len / 4, 0.35, rev=0.05)
            for k in range(8):
                sh = highpass(noise(0.05, rng), 6000) * exp_env(0.05, 0.012 if k % 2 else 0.02)
                mix.add(sh, bi * bar_len + k * bar_len / 8, 0.07 if k % 2 else 0.11, pan=-0.4, rev=0.1)

    return mix.render(0.8 if name != "musique_fin" else 1.0)


MUSIC = {
    "musique_accueil": "Écran d'accueil et menus (boucle)",
    "musique_partie": "Pendant la partie (boucle, discrète)",
    "musique_fin": "Résumé de fin de partie, après le son de victoire ou de défaite (boucle calme)",
}
MUSIC_VOLUME = {"musique_accueil": 0.6, "musique_partie": 0.45, "musique_fin": 0.55}


def write_catalogue():
    """Écrit audio/sons.json, la liste que la session 1 lit pour brancher les sons."""
    entries = []
    for name, (_, usage, vol) in SFX.items():
        entries.append({"nom": name, "fichier": f"audio/sons/{name}.ogg", "type": "bruitage",
                        "usage": usage, "volume": vol, "boucle": False})
    for name, usage in MUSIC.items():
        entries.append({"nom": name, "fichier": f"audio/musique/{name}.ogg", "type": "musique",
                        "usage": usage, "volume": MUSIC_VOLUME[name], "boucle": True})
    doc = {
        "version": 1,
        "format": "OGG Vorbis, 44,1 kHz ; bruitages en mono, musique en stéréo",
        "volume_note": ("Volumes déjà homogènes dans les fichiers (bruitages -18 LUFS, musique -23 LUFS). "
                        "« volume » est le gain conseillé (0 à 1), à multiplier par le réglage du joueur."),
        "sons": entries,
    }
    (ROOT / "sons.json").write_text(json.dumps(doc, ensure_ascii=False, indent=1) + "\n")


def main():
    report = {"sons": [], "musique": []}
    for i, (name, (fn, usage, vol)) in enumerate(SFX.items()):
        rng = np.random.default_rng(SEED + 100 + i)
        x = trim_tail(fn(rng))
        x = normalize(x, LUFS_SFX)
        write_ogg(x, ROOT / "sons" / f"{name}.ogg", 4)
        report["sons"].append({"nom": name, "duree_s": round(len(x) / SR, 3),
                               "lufs": round(loudness(x), 1),
                               "crete_dbfs": round(20 * np.log10(np.max(np.abs(x))), 1)})
    for i, name in enumerate(MUSIC):
        rng = np.random.default_rng(SEED + 200 + i)
        x = normalize(music_track(name, rng), LUFS_MUSIC)
        write_ogg(x, ROOT / "musique" / f"{name}.ogg", 3)
        seam = float(np.max(np.abs(x[:, 0] - x[:, -1])))
        report["musique"].append({"nom": name, "duree_s": round(x.shape[1] / SR, 3),
                                  "lufs": round(loudness(x), 1),
                                  "crete_dbfs": round(20 * np.log10(np.max(np.abs(x))), 1),
                                  "saut_a_la_couture": round(seam, 4)})
    write_catalogue()
    (ROOT / "outils" / "releve.json").write_text(json.dumps(report, ensure_ascii=False, indent=1) + "\n")
    print(json.dumps(report, ensure_ascii=False))


if __name__ == "__main__":
    main()
