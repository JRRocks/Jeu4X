// Page « Progrès de l'IA » (S4, DO-005 à DO-007). Aucune bibliothèque : SVG écrit à la main.
// Lit tournois/index.json puis chaque fichier au format « jeu4x-tournoi 1 » (voir LISEZMOI.md).
"use strict";

const CLANS = ["Crocs-Rouges", "Murailliers", "Veilleurs d'Astres", "Vents-Errants"];
const NS = "http://www.w3.org/2000/svg";
const nf = new Intl.NumberFormat("fr-FR");
const pct = (x) => new Intl.NumberFormat("fr-FR", { style: "percent", maximumFractionDigits: 1 }).format(x);

function el(nom, attrs = {}, parent) {
  const e = document.createElementNS(NS, nom);
  for (const [k, v] of Object.entries(attrs)) e.setAttribute(k, v);
  if (parent) parent.appendChild(e);
  return e;
}
function h(nom, attrs = {}, texte) {
  const e = document.createElement(nom);
  for (const [k, v] of Object.entries(attrs)) e.setAttribute(k, v);
  if (texte !== undefined) e.textContent = texte;
  return e;
}
function dateFr(d) {
  const m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(d || "");
  return m ? `${+m[3]}/${+m[2]}/${m[1]}` : d || "?";
}
function titreTournoi(t) {
  return `${dateFr(t.date)} · règles ${t.regles}`;
}
function estHasard(ia) {
  return /^hasard/.test(ia.nom);
}

// --- Bulle d'aide au survol ou au toucher -----------------------------------------------
const bulle = document.getElementById("bulle");
function montrer(evt, lignes) {
  bulle.replaceChildren(...lignes.map((l, i) => (i === 0 ? h("strong", {}, l) : h("div", {}, l))));
  bulle.hidden = false;
  const x = evt.clientX ?? (evt.touches && evt.touches[0].clientX) ?? 0;
  const y = evt.clientY ?? (evt.touches && evt.touches[0].clientY) ?? 0;
  const r = bulle.getBoundingClientRect();
  bulle.style.left = Math.max(8, Math.min(window.innerWidth - r.width - 8, x + 12)) + "px";
  bulle.style.top = Math.max(8, y - r.height - 12) + "px";
}
function cacher() { bulle.hidden = true; }
function survol(cible, lignes) {
  cible.addEventListener("pointerenter", (e) => montrer(e, lignes));
  cible.addEventListener("pointermove", (e) => montrer(e, lignes));
  cible.addEventListener("pointerleave", cacher);
  cible.addEventListener("pointerdown", (e) => montrer(e, lignes));
}
document.addEventListener("scroll", cacher, { passive: true });

// --- Tuiles ---------------------------------------------------------------------------------
function tuiles(tournois) {
  const zone = document.getElementById("tuiles");
  const dernier = tournois[tournois.length - 1];
  const meilleure = [...dernier.ia].sort((a, b) => b.elo - a.elo)[0];
  const parties = tournois.reduce((s, t) => s + (t.parties || 0), 0);
  const versions = new Set(tournois.flatMap((t) => t.ia.map((i) => i.nom))).size;
  const items = [
    [meilleure.nom, "meilleure IA du dernier tournoi"],
    [nf.format(meilleure.elo), "sa note Elo (hasard = 1000)"],
    [nf.format(parties), "parties jouées en tournoi"],
    [nf.format(versions), "versions d'IA essayées"],
  ];
  zone.replaceChildren(...items.map(([v, l]) => {
    const d = h("div", { class: "tuile" });
    d.append(h("div", { class: "valeur" }, v), h("div", { class: "libelle" }, l));
    return d;
  }));
}

// --- Courbe : la meilleure IA de chaque tournoi ---------------------------------------------
function courbe(tournois) {
  const zone = document.getElementById("courbe");
  const pts = tournois.map((t, i) => {
    const best = [...t.ia].sort((a, b) => b.elo - a.elo)[0];
    return { i, t, best };
  });
  const L = largeur(zone), H = L < 480 ? 220 : 260, g = 48, d = 16, hauteurHaut = 24, bas = 40;
  const svg = el("svg", { viewBox: `0 0 ${L} ${H}`, width: L, height: H });
  const max = Math.max(1100, ...pts.map((p) => p.best.elo));
  const min = 1000;
  const pas = choisirPas(max - min);
  const haut = Math.ceil(max / pas) * pas;
  const y = (v) => H - bas - ((v - min) / (haut - min)) * (H - bas - hauteurHaut);
  const x = (i) => (pts.length === 1 ? (g + L - d) / 2 : g + (i * (L - g - d - 40)) / (pts.length - 1) + 20);
  for (let v = min; v <= haut; v += pas) {
    el("line", { class: "grille", x1: g, x2: L - d, y1: y(v), y2: y(v) }, svg);
    el("text", { x: g - 8, y: y(v) + 4, "text-anchor": "end" }, svg).textContent = nf.format(v);
  }
  el("line", { class: "axe", x1: g, x2: L - d, y1: y(min), y2: y(min) }, svg);
  if (pts.length > 1) {
    el("polyline", { class: "ligne", points: pts.map((p) => `${x(p.i)},${y(p.best.elo)}`).join(" ") }, svg);
  }
  pts.forEach((p, k) => {
    const cx = x(p.i), cy = y(p.best.elo);
    el("text", { x: cx, y: H - bas + 18, "text-anchor": "middle" }, svg).textContent = (L - g - d) / pts.length >= 100 ? `${k + 1} · règles ${p.t.regles}` : `n° ${k + 1}`;
    // Étiquettes directes : la première et la dernière seulement.
    if (k === 0 || k === pts.length - 1) {
      const dessous = k > 0 && pts[k - 1].best.elo > p.best.elo;
      el("text", { class: "etiquette", x: cx, y: dessous ? cy + 22 : cy - 12, "text-anchor": pts.length === 1 ? "middle" : k === 0 ? "start" : "end" }, svg)
        .textContent = `${p.best.nom} · ${nf.format(p.best.elo)}`;
    }
    const cible = el("circle", { class: "cible", cx, cy, r: 20 }, svg);
    el("circle", { class: "point", cx, cy, r: 5 }, svg);
    survol(cible, [titreTournoi(p.t), `Meilleure IA : ${p.best.nom}`, `Elo ${nf.format(p.best.elo)} · ${pct(p.best.points)} des points`, `${nf.format(p.t.parties || 0)} parties`]);
  });
  zone.replaceChildren(svg);
}
// Le SVG est dessiné à la taille réelle de sa zone, pour que le texte garde 12 px sur un téléphone.
function largeur(zone) { return Math.max(300, Math.round(zone.clientWidth || 640)); }
function choisirPas(ecart) {
  for (const p of [50, 100, 200, 250, 500, 1000]) if (ecart / p <= 5) return p;
  return 2000;
}

// --- Classement du tournoi choisi -----------------------------------------------------------
function barres(t) {
  const zone = document.getElementById("barres");
  const ia = [...t.ia].sort((a, b) => b.elo - a.elo);
  const L = largeur(zone), ligne = 34, g = Math.min(150, Math.round(L * 0.36)), d = 56;
  const H = ia.length * ligne + 8;
  const svg = el("svg", { viewBox: `0 0 ${L} ${H}`, width: L, height: H });
  const max = Math.max(...ia.map((i) => i.elo), 1);
  const w = (v) => Math.max(2, (v / max) * (L - g - d));
  ia.forEach((i, k) => {
    const yb = k * ligne + 6, hb = ligne - 12;
    el("text", { class: "etiquette", x: g - 8, y: yb + hb / 2 + 4, "text-anchor": "end" }, svg).textContent = court(i.nom, L < 480 ? 14 : 20);
    el("rect", { class: "barre" + (estHasard(i) ? " hasard" : ""), x: g, y: yb, width: w(i.elo), height: hb, rx: 4 }, svg);
    el("text", { x: g + w(i.elo) + 6, y: yb + hb / 2 + 4 }, svg).textContent = nf.format(i.elo);
    const cible = el("rect", { class: "cible", x: 0, y: yb - 4, width: L, height: ligne }, svg);
    survol(cible, [i.nom, `Elo ${nf.format(i.elo)} · ${pct(i.points)} des points`, i.description || ""].filter(Boolean));
  });
  zone.replaceChildren(svg);

  const tab = document.getElementById("table-classement");
  tab.replaceChildren();
  const tete = tab.createTHead().insertRow();
  for (const [c, n] of [["Rang", 1], ["IA", 0], ["Elo", 1], ["Points", 1], ["Description", 0]]) tete.append(h("th", n ? { class: "nombre" } : {}, c));
  const corps = tab.createTBody();
  ia.forEach((i, k) => {
    const r = corps.insertRow();
    r.append(h("td", { class: "nombre" }, String(k + 1)), h("td", {}, i.nom), h("td", { class: "nombre" }, nf.format(i.elo)),
      h("td", { class: "nombre" }, pct(i.points)), h("td", { class: "description" }, i.description || ""));
  });

  const r = t.reglages || {};
  document.getElementById("resume-tournoi").textContent =
    `Plateau ${r.taille}×${r.taille}, ${r.joueurs} joueurs` + (r.limite_tours ? `, limite ${r.limite_tours} tours` : "") +
    ` ; ${nf.format(t.parties || 0)} parties` + (t.parties_par_paire ? ` (${t.parties_par_paire} par paire)` : "") +
    (t.forfaits ? `, ${t.forfaits} forfait(s)` : "") + (t.tours_moyens ? ` ; ${String(t.tours_moyens).replace(".", ",")} tours en moyenne` : "") + ".";
}
function court(s, n) { return s.length > n ? s.slice(0, n - 1) + "…" : s; }

// --- Face à face ---------------------------------------------------------------------------
function matrice(t) {
  const tab = document.getElementById("matrice");
  tab.replaceChildren();
  const noms = [...t.ia].sort((a, b) => b.elo - a.elo).map((i) => i.nom);
  const res = new Map();
  for (const f of t.face_a_face || []) {
    res.set(f.a + "|" + f.b, f);
    if (!res.has(f.b + "|" + f.a)) res.set(f.b + "|" + f.a, { a: f.b, b: f.a, victoires: f.defaites, egalites: f.egalites, defaites: f.victoires });
  }
  const tete = tab.createTHead().insertRow();
  tete.append(h("th", {}, ""));
  for (const n of noms) tete.append(h("th", { scope: "col" }, court(n, 14)));
  const corps = tab.createTBody();
  for (const a of noms) {
    const ligne = corps.insertRow();
    ligne.append(h("th", { scope: "row" }, court(a, 16)));
    for (const b of noms) {
      const c = ligne.insertCell();
      const f = res.get(a + "|" + b);
      if (a === b || !f) { c.textContent = "—"; c.className = "vide"; continue; }
      const n = f.victoires + f.egalites + f.defaites;
      const taux = n ? (f.victoires + f.egalites / 2) / n : 0.5;
      c.style.background = teinte(taux);
      c.textContent = pct(taux);
      c.append(h("small", {}, `${f.victoires}-${f.egalites}-${f.defaites}`));
      survol(c, [`${a} contre ${b}`, `${f.victoires} victoires, ${f.egalites} égalités, ${f.defaites} défaites`]);
    }
  }
}
// Divergent : rouge (perd) ← gris neutre à 50 % → bleu (gagne). Intensité plafonnée pour garder le texte lisible.
function teinte(taux) {
  const ecart = Math.min(1, Math.abs(taux - 0.5) * 2);
  const part = Math.round(ecart * 45);
  const pole = taux >= 0.5 ? "var(--accent)" : "var(--alerte)";
  return `color-mix(in oklab, ${pole} ${part}%, var(--neutre))`;
}

// --- Clans : dernier fichier d'équilibre (terrain d'essai `duree`), sinon le tournoi --------
// Un clan peut arriver par son numéro (0 à 3) ou par son nom (terrain d'essai de S3).
function indiceClan(c) {
  if (typeof c === "number") return c;
  const i = CLANS.indexOf(String(c));
  return i >= 0 ? i : null;
}
function barresClans(zone, clans, equilibre) {
  const L = largeur(zone), ligne = 34, g = Math.min(150, Math.round(L * 0.4)), d = 56, H = clans.length * ligne + 8;
  const svg = el("svg", { viewBox: `0 0 ${L} ${H}`, width: L, height: H });
  clans.forEach((c, k) => {
    const yb = k * ligne + 6, hb = ligne - 12, w = Math.max(2, c.taux * (L - g - d));
    const i = indiceClan(c.clan);
    const nom = i !== null ? CLANS[i] : String(c.clan);
    c = { ...c, clan: i !== null ? i : 0 };
    el("text", { class: "etiquette", x: g - 8, y: yb + hb / 2 + 4, "text-anchor": "end" }, svg).textContent = nom;
    el("rect", { x: g, y: yb, width: w, height: hb, rx: 4, fill: `var(--clan${c.clan})` }, svg);
    el("text", { x: g + w + 6, y: yb + hb / 2 + 4 }, svg).textContent = pct(c.taux);
    const cible = el("rect", { class: "cible", x: 0, y: yb - 4, width: L, height: ligne }, svg);
    survol(cible, [nom, `${pct(c.taux)} de victoires sur ${nf.format(c.parties)} parties`]);
  });
  if (equilibre > 0) {
    // Repère : la part qu'aurait chaque clan si tous se valaient (1 sur le nombre de joueurs).
    const x = g + equilibre * (L - g - d);
    el("line", { x1: x, x2: x, y1: 0, y2: H, class: "repere" }, svg);
  }
  zone.append(svg);
}
function clans(t, equilibres) {
  const carte = document.getElementById("carte-clans");
  const zone = document.getElementById("clans");
  const aide = document.getElementById("aide-clans");
  zone.replaceChildren();
  const e = equilibres[equilibres.length - 1];
  if (e && Array.isArray(e.formats) && e.formats.length) {
    carte.hidden = false;
    aide.textContent = `Parties de l'IA ${e.ia || "?"} contre elle-même, chaque clan tiré au sort (${dateFr(e.date)}, règles ${e.regles}). Un équilibre parfait donne la même part à tous les clans : une victoire sur deux à 2 joueurs, une sur trois à 3, une sur quatre à 4.`;
    for (const f of e.formats) {
      const titre = `À ${f.joueurs} joueurs` + (f.parties ? ` · ${nf.format(f.parties)} parties` : "") +
        (f.tours_moyenne ? ` · ${String(f.tours_moyenne).replace(".", ",")} tours en moyenne` : "");
      zone.append(h("h3", { class: "sous-graphe" }, titre));
      if (f.fins) {
        const fr = (v) => String(v).replace(".", ",");
        zone.append(h("p", { class: "aide" }, `Fins de partie : capitale prise ${fr(f.fins.capitale ?? 0)} %, seuil de points ${fr(f.fins.seuil ?? 0)} %, nulle ${fr(f.fins.nulle ?? 0)} %. Trait vertical : part égale pour tous (1 sur ${f.joueurs}).`));
      }
      barresClans(zone, (f.clans || []).map((c) => ({ clan: c.clan, parties: c.jouees || 0, taux: (c.victoires_pct || 0) / 100 })), f.joueurs ? 1 / f.joueurs : 0);
    }
    return;
  }
  if (Array.isArray(t.clans) && t.clans.length) {
    carte.hidden = false;
    aide.textContent = "Part des victoires de chaque clan dans le tournoi choisi. Un équilibre parfait donne la même part à tous.";
    barresClans(zone, t.clans.map((c) => ({ clan: c.clan, parties: c.parties, taux: c.parties ? c.victoires / c.parties : 0 })), (t.reglages && t.reglages.joueurs) ? 1 / t.reglages.joueurs : 0);
    return;
  }
  carte.hidden = true;
}

// --- Liste des tournois --------------------------------------------------------------------
function liste(tournois) {
  const tab = document.getElementById("table-tournois");
  tab.replaceChildren();
  const tete = tab.createTHead().insertRow();
  for (const [c, n] of [["Date", 0], ["Règles", 1], ["IA", 1], ["Parties", 1], ["Meilleure IA", 0]]) tete.append(h("th", n ? { class: "nombre" } : {}, c));
  const corps = tab.createTBody();
  [...tournois].reverse().forEach((t) => {
    const best = [...t.ia].sort((a, b) => b.elo - a.elo)[0];
    const r = corps.insertRow();
    r.append(h("td", {}, dateFr(t.date)), h("td", { class: "nombre" }, String(t.regles)), h("td", { class: "nombre" }, String(t.ia.length)),
      h("td", { class: "nombre" }, nf.format(t.parties || 0)), h("td", {}, `${best.nom} (${nf.format(best.elo)})`));
  });
}

// --- Chargement ----------------------------------------------------------------------------
async function charger() {
  const idx = await (await fetch("tournois/index.json", { cache: "no-cache" })).json();
  const lire = async (nom) => {
    try { return await (await fetch("tournois/" + encodeURIComponent(nom), { cache: "no-cache" })).json(); }
    catch (e) { console.warn("fichier illisible", nom, e); return null; }
  };
  const tournois = [], equilibres = [];
  for (const nom of idx.tournois || []) {
    const t = await lire(nom);
    if (t && t.format === "jeu4x-tournoi 1" && Array.isArray(t.ia) && t.ia.length) tournois.push(t);
  }
  for (const nom of idx.equilibres || []) {
    const e = await lire(nom);
    if (e && e.format === "jeu4x-equilibre 1") equilibres.push(e);
  }
  return { tournois, equilibres };
}

charger().then(({ tournois, equilibres }) => {
  if (!tournois.length) throw new Error("aucun tournoi");
  tuiles(tournois);
  courbe(tournois);
  liste(tournois);
  const choix = document.getElementById("choix-tournoi");
  tournois.forEach((t, i) => choix.append(h("option", { value: i }, titreTournoi(t))));
  choix.value = String(tournois.length - 1);
  const afficher = () => { const t = tournois[+choix.value]; barres(t); matrice(t); clans(t, equilibres); };
  choix.addEventListener("change", afficher);
  afficher();
  let attente;
  let ancienne = window.innerWidth;
  window.addEventListener("resize", () => {
    if (window.innerWidth === ancienne) return;
    ancienne = window.innerWidth;
    clearTimeout(attente);
    attente = setTimeout(() => { courbe(tournois); afficher(); }, 150);
  });
}).catch((e) => {
  console.error(e);
  document.querySelector("main").replaceChildren(h("p", { class: "vide-message" },
    "Aucun résultat de tournoi à afficher pour l'instant. (En ouvrant le fichier directement, le navigateur bloque la lecture des données : servez le dossier par un petit serveur web.)"));
});
