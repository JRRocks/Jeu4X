// Interface commune de la scène témoin : mêmes éléments et mêmes textes que l'essai 0.1.48.
// Chaque style l'habille par sa feuille CSS (S.css) et ses icônes (S.icon).
(function (global) {
  'use strict';
  // Icônes dessinées ici (traits simples), recolorées par currentColor.
  const IC = {
    vivres: '<path d="M12 22V9M12 9c-3-1-4-4-4-6 3 0 4 3 4 6zm0 0c3-1 4-4 4-6-3 0-4 3-4 6zM12 15c-3-1-5-3-5-6 3 0 5 3 5 6zm0 0c3-1 5-3 5-6-3 0-5 3-5 6z"/>',
    terres: '<path d="M6 22V3M6 4h11l-3 4 3 4H6"/>',
    menu: '<path d="M3 7l9-4 9 4-9 4zM3 12l9 4 9-4M3 17l9 4 9-4"/>',
    capitale: '<path d="M3 20h18M5 20V11l7-6 7 6v9M10 20v-5h4v5M8 3l2 2M16 3l-2 2"/>',
    evolution: '<path d="M12 22V12M12 12l-5-4M12 12l5-3M7 8a3 3 0 1 1 0-.1M17 9a3 3 0 1 1 0-.1M12 7a3 3 0 1 1 0-.1"/>',
    annuler: '<path d="M8 6L3 11l5 5M3 11h11a6 6 0 0 1 0 12h-3"/>',
    sablier: '<path d="M6 2h12M6 22h12M7 2c0 6 10 6 10 10S7 16 7 22M17 2c0 6-10 6-10 10s10 4 10 10"/>',
    crocs: '<path d="M4 6h16l-3 6-2-3-3 9-3-9-2 3z"/>',
    mur: '<path d="M4 20V8h3v3h3V8h4v3h3V8h3v12z"/>',
    veil: '<path d="M12 2l2.5 7H22l-6 4.5 2.3 7.5L12 16.5 5.7 21 8 13.5 2 9h7.5z"/>',
    vents: '<path d="M3 9h12a3 3 0 1 0-3-3M3 14h16a3 3 0 1 1-3 3M3 19h8"/>',
    lune: '<path d="M20 15A8 8 0 1 1 10 4a7 7 0 0 0 10 11z"/>'
  };
  function icon(name, S, cls) {
    if (S.icon) { const r = S.icon(name); if (r) return r; }
    return '<svg class="ic ' + (cls || '') + '" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="' + (S.iconW || 2) + '" stroke-linecap="round" stroke-linejoin="round">' + IC[name] + '</svg>';
  }
  function topbar(T, S, moment) {
    const nuit = moment === 'nuit';
    return `
    <div class="statut"><span>${T.heure}</span><span class="statut-d">▾ ◆ ▮</span></div>
    <div class="carte-haut">
      <div class="embleme">${icon('crocs', S, 'clanic')}</div>
      <div class="tour"><div class="tour-l">${nuit ? icon('lune', S, 'petit') : ''}${T.tour}</div><div class="tour-n">${T.n}</div></div>
      <div class="res">${icon('vivres', S)}<b>${T.vivres}</b><small>${T.gain}</small></div>
      <div class="res">${icon('terres', S)}<b>${T.terres}</b><small>${T.sur}</small></div>
      <div class="menu">${icon('menu', S)}</div>
    </div>
    <div class="puces">${T.chips.map(([c, t]) => `<div class="puce puce-${c}"><i class="pt pt-${c}"></i>${t.replace('(vous)', '<em>(vous)</em>')}</div>`).join('')}</div>`;
  }
  function bottom(I, S) {
    return `
    <div class="panneau">
      <div class="poignee"></div>
      <p class="consigne">${I.consigne}</p>
      <div class="boutons">
        <div class="btn">${icon('capitale', S)}<span>${I.boutons[0]}</span></div>
        <div class="btn">${icon('evolution', S)}<span>${I.boutons[1]}</span></div>
        <div class="btn off">${icon('annuler', S)}<span>${I.boutons[2]}</span></div>
      </div>
      <div class="fin">${icon('sablier', S)}<span>${I.fin}</span></div>
    </div>`;
  }
  global.UI = { icon, topbar, bottom, IC };
})(typeof window !== 'undefined' ? window : globalThis);
