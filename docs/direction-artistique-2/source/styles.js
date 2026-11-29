// Styles de S6.2 : palettes, peintres de faces, interface. Les styles 3D (Blender) n'ont ici que leur interface.
(function (global) {
  'use strict';
  const { mix, mul } = ISO;
  const STYLES = {};
  const GF = fam => 'https://fonts.googleapis.com/css2?' + fam.map(f => 'family=' + f).join('&') + '&display=block';

  // Teinte de nuit commune : vers un bleu nuit, plus sombre, un peu désaturée.
  function nuitDe(c, bleu, k) { return mul(mix(c, bleu || '#1b2550', k == null ? 0.55 : k), 0.72); }
  // Ombrage plat en trois tons (dessus, gauche, droite)
  function tons(c, role, f) { return role === 'top' ? c : role === 'left' ? mul(c, f ? f[0] : 0.9) : mul(c, f ? f[1] : 0.72); }
  // Lueurs de nuit : halo sous les villes et autour des yeux du monstre.
  function lueurs(cam, sc, ctx, scene, coul, rayon, op) {
    if (!ctx.night) return '';
    let s = '';
    const lieux = scene ? (scene.nuit.lieux || []) : [];
    lieux.filter(l => l.type === 'ville').forEach(l => { const [i, j] = l.case.split(',').map(Number); const [x, y] = cam.p(i, j, 0.15); s += `<ellipse cx="${x}" cy="${y}" rx="${cam.hw * rayon}" ry="${cam.hw * rayon * 0.6}" fill="url(#halo)" opacity="${op}" style="mix-blend-mode:screen"/>`; });
    if (!scene) { const [x, y] = cam.p(0, 0, 0.15); s += `<ellipse cx="${x}" cy="${y}" rx="${cam.hw * 0.9}" ry="${cam.hw * 0.55}" fill="url(#haloM)" opacity="${op}" style="mix-blend-mode:screen"/>`; }
    if (scene) (scene.nuit.monstres || []).forEach(m => { const [i, j] = m.case.split(',').map(Number); const [x, y] = cam.p(i, j, 0.2); s += `<ellipse cx="${x}" cy="${y}" rx="${cam.hw * 0.9}" ry="${cam.hw * 0.55}" fill="url(#haloM)" opacity="${op}" style="mix-blend-mode:screen"/>`; });
    return s;
  }
  function halos(c1, c2) {
    return `<radialGradient id="halo"><stop offset="0" stop-color="${c1}" stop-opacity="0.85"/><stop offset="0.5" stop-color="${c1}" stop-opacity="0.3"/><stop offset="1" stop-color="${c1}" stop-opacity="0"/></radialGradient>
            <radialGradient id="haloM"><stop offset="0" stop-color="${c2}" stop-opacity="0.7"/><stop offset="1" stop-color="${c2}" stop-opacity="0"/></radialGradient>`;
  }

  // =====================================================================
  // DB-002 · Ligne claire : bande dessinée franco-belge, trait noir d'épaisseur constante, aplats sans dégradé.
  // =====================================================================
  (function () {
    const S = {
      num: 'DB-002', nom: 'Ligne claire', idee: 'Une case de bande dessinée : trait noir d’épaisseur égale, aplats francs, ciel crème.',
      fonts: GF(['Patrick+Hand+SC', 'Patrick+Hand']),
      hw: 104, X0: 610, Y0: 1300, slabT: 0.16, waterDrop: 0.05,
      strata: [['#b98551', 0.55], ['#d9a86c', 0.45]],
      col: { plaine: '#bcd67c', foret: '#86b562', colline: '#e8bf6e', montagne: '#c4c0cf', eau: '#5fb0e0', terre: '#b98551', tronc: '#8a5a33',
        feuille: '#3f9a58', feuille2: '#5cb468', roche: '#a9a4b8', neige: '#ffffff', ecume: '#e8f6ff', herbe2: '#8fb456', tente: '#f2e3c4', pierre: '#e6dcc8',
        murClair: '#fbf3e0', bois: '#7a4b2a', or: '#ffcf3a', monture: '#c98d55', peau: '#f6d2b0', corne: '#fff6e0', metal: '#d8dde4', plume: '#ffffff',
        monstre: '#5b5f96', oeil: '#d6ff6a', gouffre: '#1c1830', roche2: '#8f8aa0', nuage: '#ffffff', nuageSol: '#eef3f7', colline2: '#dcae5a' },
      clan: { crocs: { c: '#e2402f', d: '#9c2418', toit: '#e2402f' }, mur: { c: '#f3c623', d: '#b78a10', toit: '#f3c623' },
              veil: { c: '#3f5fd1', d: '#26388a', toit: '#3f5fd1' }, vents: { c: '#f4f4f0', d: '#9aa3a8', toit: '#5cc7b8' } },
      ink: '#1b1b1f'
    };
    const W = 2.6;
    S.defs = m => halos('#ffd27a', '#d6ff6a') + `<filter id="lc" x="-20%" y="-20%" width="140%" height="140%"><feMorphology in="SourceAlpha" operator="dilate" radius="2.6" result="d"/><feFlood flood-color="#1b1b1f"/><feComposite in2="d" operator="in"/><feMerge><feMergeNode/><feMergeNode in="SourceGraphic"/></feMerge></filter>`;
    S.pieceAttr = (pc, ctx) => (pc.isSlab || pc.deco) ? '' : 'filter="url(#lc)"';
    function col(c, ctx) { return ctx.night ? nuitDe(c, '#1d2a5a', 0.5) : c; }
    S.face = (d, f, lam, role, ctx) => {
      let c = col(f.c, ctx);
      if (f.k === 'nuage') c = ctx.night ? '#6b7499' : c;
      const fill = tons(c, role, [0.92, 0.76]);
      const sw = f.k === 'socle' || f.k === 'terrain' || f.k === 'eau' ? W * 0.8 : W;
      const noStroke = f.k === 'ecume' || f.k === 'anneau' || f.round;
      return `<path d="${d}" fill="${fill}" stroke="${noStroke ? fill : S.ink}" stroke-width="${noStroke ? 0.8 : sw}" stroke-linejoin="round"/>` +
        (f.k === 'anneau' ? `<path d="${d}" fill="none" stroke="${S.ink}" stroke-width="${W}"/>` : '');
    };
    S.ball = (cx, cy, r, f, ctx) => {
      let c = col(f.c, ctx); if (f.k === 'nuage' && ctx.night) c = '#6b7499';
      if (f.k === 'oeil') return `<circle cx="${cx}" cy="${cy}" r="${r}" fill="${f.c}"/>`;
      return `<circle cx="${cx}" cy="${cy}" r="${r}" fill="${c}" stroke="${S.ink}" stroke-width="${W}"/>` +
        `<path d="M${cx + r * 0.15},${cy + r * 0.92} A${r * 0.95},${r * 0.95} 0 0 0 ${cx + r * 0.92},${cy + r * 0.2} A${r * 1.1},${r * 1.1} 0 0 1 ${cx + r * 0.15},${cy + r * 0.92}Z" fill="${mul(c, 0.78)}"/>`;
    };
    S.line = (A, B, w, f, ctx) => `<line x1="${A[0]}" y1="${A[1]}" x2="${B[0]}" y2="${B[1]}" stroke="${S.ink}" stroke-width="${w + 2 * W}" stroke-linecap="round"/><line x1="${A[0]}" y1="${A[1]}" x2="${B[0]}" y2="${B[1]}" stroke="${col(f.c, ctx)}" stroke-width="${w}" stroke-linecap="round"/>`;
    S.afterAll = (cam, sc, ctx, scene) => lueurs(cam, sc, ctx, scene, '#ffd27a', 1.1, 0.9);
    S.fond = (m, v) => m === 'nuit'
      ? `<div style="position:absolute;inset:0;background:linear-gradient(#141a3a,#28305e 60%,#3a3f70)"></div>${etoiles()}`
      : `<div style="position:absolute;inset:0;background:linear-gradient(#f7efd8,#f3e3bd)"></div>`;
    function etoiles() { const R = ISO.rng(5); let s = '<svg width="1080" height="2400" style="position:absolute">'; for (let q = 0; q < 70; q++) s += `<circle cx="${R() * 1080}" cy="${R() * 1500}" r="${1.5 + R() * 3}" fill="#fff6c8" opacity="${0.4 + R() * 0.6}"/>`; return s + '</svg>'; }
    S.iconW = 2.4;
    S.css = (m) => {
      const n = m === 'nuit';
      const papier = n ? '#2a3163' : '#fffaf0', encre = n ? '#f6efd9' : '#1b1b1f';
      return `
      body { font-family: 'Patrick Hand', sans-serif; color: ${encre}; }
      .statut { color: ${n ? '#f6efd9' : '#1b1b1f'}; font-family: 'Patrick Hand SC'; }
      .carte-haut { background: ${papier}; border: 6px solid #1b1b1f; border-radius: 28px; box-shadow: 10px 10px 0 #1b1b1f; }
      .embleme { background: #e2402f; border: 5px solid #1b1b1f; color: #fff; }
      .tour-l { font-family: 'Patrick Hand SC'; } .tour-n { font-family: 'Patrick Hand SC'; }
      .res b { font-family: 'Patrick Hand SC'; font-weight: 400; } .res small { color: ${n ? '#b9c0ff' : '#3a7d2c'}; }
      .res .ic { color: ${n ? '#ffcf3a' : '#c27a10'}; }
      .puce { background: ${papier}; border: 5px solid #1b1b1f; border-radius: 46px; box-shadow: 6px 6px 0 #1b1b1f; color: ${encre}; }
      .pt { border: 4px solid #1b1b1f; } .pt-crocs { background: #e2402f; } .pt-mur { background: #f3c623; }
      .puce-crocs { font-weight: 700; } .puce em { font-family: 'Patrick Hand SC'; }
      .panneau { background: ${papier}; border-top: 7px solid #1b1b1f; border-radius: 48px 48px 0 0; }
      .poignee { background: #1b1b1f; }
      .consigne { font-size: 52px; }
      .btn { background: ${n ? '#353d78' : '#fff1c9'}; border: 5px solid #1b1b1f; border-radius: 28px; box-shadow: 7px 7px 0 #1b1b1f; font-family: 'Patrick Hand SC'; font-size: 44px; }
      .btn.off { opacity: 1; color: ${n ? '#8d92b8' : '#9b9384'}; background: ${n ? '#2a3163' : '#f1ebdc'}; box-shadow: none; border-style: dashed; }
      .fin { background: #e2402f; color: #fff; border: 6px solid #1b1b1f; border-radius: 40px; box-shadow: 10px 10px 0 #1b1b1f; font-family: 'Patrick Hand SC'; font-size: 76px; text-shadow: 3px 3px 0 #1b1b1f; }
      .pl-titre h1 { font-family: 'Patrick Hand SC'; } .pl-sec { font-family: 'Patrick Hand SC'; }
      body.v-planche #fond { background: #fffaf0; }
      `;
    };
    STYLES['DB-002'] = S;
  })();

  // Outils partagés
  function subdiv(P, cam, R, n) { // découpe un quadrilatère (dessus de case) en n × n vitres légèrement irrégulières
    const out = []; const lerp = (a, b, t) => [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t];
    const g = []; for (let u = 0; u <= n; u++) { g.push([]); for (let v = 0; v <= n; v++) { let p = lerp(lerp(P[0], P[1], v / n), lerp(P[3], P[2], v / n), u / n); if (u > 0 && u < n && v > 0 && v < n) p = [p[0] + (R() - 0.5) * 0.12, p[1] + (R() - 0.5) * 0.12, p[2]]; g[u].push(p); } }
    for (let u = 0; u < n; u++) for (let v = 0; v < n; v++) out.push([g[u][v], g[u][v + 1], g[u + 1][v + 1], g[u + 1][v]]);
    return out.map(q => 'M' + q.map(p => cam.p(p[0], p[1], p[2]).map(v => v.toFixed(1)).join(',')).join('L') + 'Z');
  }
  function etoiles(n, h, c) { const R = ISO.rng(5); let s = '<svg width="1080" height="2400" style="position:absolute">'; for (let q = 0; q < n; q++) s += `<circle cx="${R() * 1080}" cy="${R() * h}" r="${1.5 + R() * 3}" fill="${c}" opacity="${0.4 + R() * 0.6}"/>`; return s + '</svg>'; }
  function grain(op, freq, blend) { return `<svg width="1080" height="2400" style="position:absolute;left:0;top:0;mix-blend-mode:${blend || 'multiply'};opacity:${op}"><filter id="gr"><feTurbulence type="fractalNoise" baseFrequency="${freq || 0.9}" numOctaves="2" seed="3"/><feColorMatrix type="saturate" values="0"/></filter><rect width="1080" height="2400" filter="url(#gr)"/></svg>`; }

  // =====================================================================
  // DB-003 · Taille-douce : gravure sur cuivre coloriée à la main, comme les vieilles cartes.
  // =====================================================================
  (function () {
    const S = {
      num: 'DB-003', nom: 'Taille-douce', idee: 'Une carte gravée au burin puis coloriée au lavis : hachures, papier vergé, cartouches.',
      fonts: GF(['IM+Fell+English+SC', 'IM+Fell+English:ital@0;1']),
      slabT: 0.12, waterDrop: 0.04,
      strata: [['#cdb791', 1]],
      col: { plaine: '#cfd39b', foret: '#a9b783', colline: '#dcc08f', montagne: '#cfc8b6', eau: '#a9c3c4', terre: '#cdb791', tronc: '#8a6a45',
        feuille: '#8fa877', feuille2: '#a5b98a', roche: '#d2c9b4', neige: '#f6f0e0', ecume: '#2b2118', herbe2: '#2b2118', tente: '#eadcbc', pierre: '#e5dac2',
        murClair: '#f2e8d0', bois: '#5a4330', or: '#d4a02c', monture: '#b48a5c', peau: '#efd6b5', corne: '#f2e8d0', metal: '#cfcabd', plume: '#f2e8d0',
        monstre: '#7d86a8', monstre2: '#aab3cf', oeil: '#e9ff9a', gouffre: '#2b2118', roche2: '#bdb3a0', nuage: '#f7f0de', nuageSol: '#efe4c8', colline2: '#d9b985' },
      clan: { crocs: { c: '#c8452c', d: '#8e2a18' }, mur: { c: '#e0ac2e', d: '#a57a14' }, veil: { c: '#3d5c9a', d: '#253a6a' }, vents: { c: '#7fb3a3', d: '#4c7d70', toit: '#7fb3a3' } }
    };
    let ink = '#2b2118';
    const hatch = (id, gap, ang, w, c) => `<pattern id="${id}" width="${gap}" height="${gap}" patternUnits="userSpaceOnUse" patternTransform="rotate(${ang})"><line x1="0" y1="0" x2="0" y2="${gap}" stroke="${c}" stroke-width="${w}"/></pattern>`;
    S.defs = m => {
      const c = m === 'nuit' ? '#e9dcb8' : ink;
      return hatch('h1', 7, 30, 1.1, c) + hatch('h2', 4.2, 30, 1.2, c) + hatch('h3', 4.2, -40, 1.0, c) + hatch('hv', 5, 0, 0.9, c) +
        `<pattern id="eauh" width="40" height="9" patternUnits="userSpaceOnUse"><path d="M0 5 Q10 1 20 5 T40 5" fill="none" stroke="${c}" stroke-width="1"/></pattern>
         <pattern id="pts" width="9" height="9" patternUnits="userSpaceOnUse"><circle cx="2" cy="2" r="0.9" fill="${c}"/><circle cx="6.5" cy="6" r="0.7" fill="${c}"/></pattern>
         <filter id="trem"><feTurbulence type="fractalNoise" baseFrequency="0.04" numOctaves="2" seed="4"/><feDisplacementMap in="SourceGraphic" scale="3"/></filter>` +
        halos('#ffcf7a', '#e9ff9a');
    };
    S.boardAttr = m => 'filter="url(#trem)"';
    function lav(c, ctx) { return ctx.night ? mul(mix(c, '#1e2740', 0.62), 0.85) : mix(c, '#efe4c8', 0.25); }
    S.face = (d, f, lam, role, ctx) => {
      const L = ctx.night ? '#e9dcb8' : ink;
      let c = lav(f.c, ctx);
      if (f.k === 'ecume' || f.k === 'herbe') return `<path d="${d}" fill="none" stroke="${L}" stroke-width="1.1"/>`;
      if (f.k === 'anneau') return `<path d="${d}" fill="${f.c}" fill-opacity="0.55" stroke="${L}" stroke-width="1.6"/><path d="${d}" fill="url(#pts)"/>`;
      let s = `<path d="${d}" fill="${c}" stroke="${L}" stroke-width="1.6" stroke-linejoin="round"/>`;
      if (f.k === 'eau' && role === 'top') s += `<path d="${d}" fill="url(#eauh)" opacity="0.75"/>`;
      else if (role === 'right') s += `<path d="${d}" fill="url(#h2)"/>` + (f.k === 'socle' ? `<path d="${d}" fill="url(#h3)" opacity="0.7"/>` : '');
      else if (role === 'left') s += `<path d="${d}" fill="url(#h1)" opacity="0.85"/>`;
      else if (f.k === 'terrain' && f.c === S.col.plaine) s += `<path d="${d}" fill="url(#pts)" opacity="0.35"/>`;
      if (f.k === 'roche' && role !== 'top' && lam < 0.4) s += `<path d="${d}" fill="url(#h3)"/>`;
      return s;
    };
    S.ball = (cx, cy, r, f, ctx) => {
      const L = ctx.night ? '#e9dcb8' : ink;
      if (f.k === 'oeil') return `<circle cx="${cx}" cy="${cy}" r="${r * 1.2}" fill="${f.c}"/>`;
      const c = f.k === 'nuage' ? (ctx.night ? '#2e3654' : '#f7f0de') : lav(f.c, ctx);
      return `<circle cx="${cx}" cy="${cy}" r="${r}" fill="${c}" stroke="${L}" stroke-width="1.6"/><path d="M${cx - r * 0.3},${cy + r * 0.95} A${r},${r} 0 0 0 ${cx + r},${cy} A${r * 1.25},${r * 1.25} 0 0 1 ${cx - r * 0.3},${cy + r * 0.95}Z" fill="url(#h2)"/>`;
    };
    S.line = (A, B, w, f, ctx) => `<line x1="${A[0]}" y1="${A[1]}" x2="${B[0]}" y2="${B[1]}" stroke="${ctx.night ? '#e9dcb8' : ink}" stroke-width="${Math.max(2, w)}" stroke-linecap="round"/>`;
    S.afterAll = (cam, sc, ctx, scene) => lueurs(cam, sc, ctx, scene, '#ffcf7a', 1.0, 0.85);
    function rose(x, y, r, c) {
      let s = `<g transform="translate(${x},${y})" stroke="${c}" fill="none" stroke-width="2"><circle r="${r}"/><circle r="${r * 0.86}"/>`;
      for (let q = 0; q < 16; q++) { const a = q * Math.PI / 8, l = q % 4 === 0 ? r * 1.15 : q % 2 === 0 ? r * 0.8 : r * 0.6, w = q % 4 === 0 ? r * 0.14 : r * 0.08; const x1 = Math.cos(a) * l, y1 = Math.sin(a) * l, xl = Math.cos(a + Math.PI / 2) * w, yl = Math.sin(a + Math.PI / 2) * w; s += `<path d="M${xl},${yl}L${x1},${y1}L${-xl},${-yl}Z" fill="${q % 2 ? 'none' : c}"/>`; }
      return s + `<text y="${-r * 1.28}" text-anchor="middle" font-family="IM Fell English SC" font-size="${r * 0.42}" fill="${c}" stroke="none">N</text></g>`;
    }
    S.fond = (m, v) => {
      const n = m === 'nuit';
      return `<div style="position:absolute;inset:0;background:${n ? 'radial-gradient(ellipse at 50% 40%,#2a3352,#141a2c 80%)' : 'radial-gradient(ellipse at 50% 40%,#f4ead0,#e2cfa4 85%)'}"></div>` +
        (v !== 'planche' ? `<svg width="1080" height="2400" style="position:absolute">${rose(130, 1390, 62, n ? '#c9bb96' : '#6b5638')}
         <path d="M840 1420 q40 -30 80 0 t80 0" stroke="${n ? '#c9bb96' : '#6b5638'}" fill="none" stroke-width="2"/><text x="920" y="1465" text-anchor="middle" font-family="IM Fell English" font-style="italic" font-size="34" fill="${n ? '#c9bb96' : '#6b5638'}">Mer intérieure</text></svg>` : '') +
        grain(n ? 0.25 : 0.35, 0.8);
    };
    S.iconW = 1.7;
    S.css = (m) => {
      const n = m === 'nuit';
      const pap = n ? '#232b45' : '#f3e8cc', enc = n ? '#efe2bf' : '#2b2118', acc = '#a8321c';
      return `
      body { font-family: 'IM Fell English', serif; color: ${enc}; }
      .statut { font-family: 'IM Fell English SC'; color: ${enc}; }
      .carte-haut { background: ${pap}; border: 3px solid ${enc}; outline: 2px solid ${enc}; outline-offset: -14px; border-radius: 6px; box-shadow: 0 6px 18px rgba(40,25,10,.25); }
      .embleme { background: ${acc}; color: #f3e8cc; border: 3px double #f3e8cc; outline: 3px solid ${enc}; }
      .tour-l { font-family: 'IM Fell English SC'; font-size: 40px; } .tour-n { font-family: 'IM Fell English SC'; font-size: 84px; }
      .res b { font-weight: 400; font-family: 'IM Fell English SC'; } .res small { font-style: italic; }
      .puce { background: ${pap}; border: 2px solid ${enc}; outline: 1px solid ${enc}; outline-offset: -8px; border-radius: 4px; font-size: 40px; }
      .pt { border: 2px solid ${enc}; } .pt-crocs { background: #c8452c; } .pt-mur { background: #e0ac2e; } .puce em { font-style: italic; }
      .panneau { background: ${pap}; border-top: 4px double ${enc}; box-shadow: 0 -10px 30px rgba(40,25,10,.25); }
      .panneau::before { content: ''; position: absolute; left: 24px; right: 24px; top: 18px; bottom: 24px; border: 2px solid ${enc}; pointer-events: none; }
      .poignee { background: none; border-top: 3px solid ${enc}; border-bottom: 1px solid ${enc}; height: 9px; border-radius: 0; width: 200px; }
      .consigne { font-style: italic; font-size: 52px; text-align: center; padding: 0 30px; }
      .btn { background: ${n ? '#2c3554' : '#efe1bf'}; border: 2px solid ${enc}; outline: 1px solid ${enc}; outline-offset: -9px; border-radius: 3px; font-family: 'IM Fell English SC'; font-size: 44px; }
      .btn.off { color: ${n ? '#8c8a8a' : '#8f7f62'}; border-color: ${n ? '#6c6a70' : '#a8977a'}; outline-color: ${n ? '#6c6a70' : '#a8977a'}; }
      .fin { background: ${acc}; color: #f6ecd2; border: 3px solid ${enc}; outline: 2px solid #f6ecd2; outline-offset: -14px; border-radius: 4px; font-family: 'IM Fell English SC'; font-size: 80px; letter-spacing: 2px; }
      .pl-titre h1, .pl-sec { font-family: 'IM Fell English SC'; } .pl-lab { font-style: italic; font-size: 30px; }
      `;
    };
    STYLES['DB-003'] = S;
  })();

  // =====================================================================
  // DB-004 · Vitrail : plomb sombre, verres colorés traversés de lumière.
  // =====================================================================
  (function () {
    const S = {
      num: 'DB-004', nom: 'Vitrail', idee: 'Une verrière : chaque face est un verre serti de plomb, traversé de lumière.',
      fonts: GF(['Cinzel:wght@500;700', 'Cinzel+Decorative:wght@700']),
      slabT: 0.14, waterDrop: 0.04,
      strata: [['#6b3d2a', 1]],
      col: { plaine: '#8fd14f', foret: '#2f9e5b', colline: '#f0a830', montagne: '#9a8fd6', eau: '#2f86e0', terre: '#7a4126', tronc: '#7a4126',
        feuille: '#1f8a4c', feuille2: '#3fbf6a', roche: '#8678c8', neige: '#eaf4ff', ecume: '#bfe6ff', herbe2: '#5cae3a', tente: '#f6e7b0', pierre: '#e9dcc0',
        murClair: '#f7eccc', bois: '#7a4126', or: '#ffd24a', monture: '#c77a3a', peau: '#ffd9b0', corne: '#fff3d0', metal: '#d6e2ee', plume: '#ffffff',
        monstre: '#4b5bd6', monstre2: '#8fa2ff', oeil: '#d8ff4a', gouffre: '#0c0a14', roche2: '#6a5fa8', nuage: '#e8eef8', nuageSol: '#cfd8ea', colline2: '#e08a20' },
      clan: { crocs: { c: '#e0242a', d: '#9a1018' }, mur: { c: '#ffc21a', d: '#c08a00' }, veil: { c: '#3a3ad8', d: '#20208c' }, vents: { c: '#f2f6ff', d: '#9fb0c8', toit: '#4ad0c0' } }
    };
    const PB = '#15131a';
    S.defs = m => `<linearGradient id="verre" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#fff" stop-opacity=".45"/><stop offset=".45" stop-color="#fff" stop-opacity=".05"/><stop offset="1" stop-color="#000" stop-opacity=".25"/></linearGradient>
       <filter id="lum" x="-10%" y="-10%" width="120%" height="120%"><feGaussianBlur stdDeviation="${m === 'nuit' ? 5 : 7}" result="b"/><feComposite in="SourceGraphic" in2="b" operator="arithmetic" k1="0" k2="1" k3="${m === 'nuit' ? 0.25 : 0.5}" k4="0"/></filter>
       <pattern id="stries" width="6" height="6" patternUnits="userSpaceOnUse" patternTransform="rotate(20)"><line x1="0" y1="0" x2="0" y2="6" stroke="#fff" stroke-opacity=".12" stroke-width="2"/></pattern>` + halos('#ffb43a', '#d8ff4a');
    S.boardAttr = m => 'filter="url(#lum)"';
    function vc(c, ctx, j) { let x = j ? mul(c, j) : c; return ctx.night ? mul(mix(x, '#18225a', 0.42), 0.8) : x; }
    S.face = (d, f, lam, role, ctx, cam) => {
      const R = ctx.R; const sh = role === 'top' ? 1 : role === 'left' ? 0.82 : 0.62;
      let c = f.k === 'nuage' ? (ctx.night ? '#3a4470' : f.c) : f.c;
      if (f.k === 'ecume' || f.k === 'herbe') return `<path d="${d}" fill="${vc(c, ctx)}" opacity=".8"/>`;
      const lw = f.k === 'socle' ? 4 : 5;
      if ((f.k === 'terrain' || f.k === 'eau') && role === 'top' && f.P.length === 4) {
        return subdiv(f.P, cam, R, 2).map(q => `<path d="${q}" fill="${vc(c, ctx, 0.86 + R() * 0.3)}" stroke="${PB}" stroke-width="${lw}" stroke-linejoin="round"/><path d="${q}" fill="url(#verre)"/>`).join('') + (f.k === 'eau' ? `<path d="${d}" fill="url(#stries)"/>` : '');
      }
      if (f.k === 'anneau') return `<path d="${d}" fill="${vc(c, ctx)}" fill-opacity=".85" stroke="${PB}" stroke-width="4"/>`;
      return `<path d="${d}" fill="${vc(c, ctx, sh * (0.92 + R() * 0.16))}" stroke="${PB}" stroke-width="${f.round ? 2.5 : lw}" stroke-linejoin="round"/><path d="${d}" fill="url(#verre)"/>`;
    };
    S.ball = (cx, cy, r, f, ctx) => {
      if (f.k === 'oeil') return `<circle cx="${cx}" cy="${cy}" r="${r * 1.3}" fill="${f.c}" stroke="${PB}" stroke-width="2"/>`;
      const c = f.k === 'nuage' ? (ctx.night ? '#3a4470' : '#e8eef8') : f.c;
      return `<circle cx="${cx}" cy="${cy}" r="${r}" fill="${vc(c, ctx)}" stroke="${PB}" stroke-width="4.5"/><path d="M${cx},${cy - r} L${cx},${cy + r} M${cx - r},${cy} L${cx + r},${cy}" stroke="${PB}" stroke-width="2.5" opacity="${r > 14 ? 1 : 0}"/><circle cx="${cx}" cy="${cy}" r="${r}" fill="url(#verre)"/>`;
    };
    S.line = (A, B, w, f, ctx) => `<line x1="${A[0]}" y1="${A[1]}" x2="${B[0]}" y2="${B[1]}" stroke="${PB}" stroke-width="${w + 5}" stroke-linecap="round"/><line x1="${A[0]}" y1="${A[1]}" x2="${B[0]}" y2="${B[1]}" stroke="${vc(f.c, ctx)}" stroke-width="${w}" stroke-linecap="round"/>`;
    S.afterAll = (cam, sc, ctx, scene) => lueurs(cam, sc, ctx, scene, '#ffb43a', 1.3, 1);
    function rosace(cx, cy, r, n) {
      const R = ISO.rng(9); let s = '';
      const cols = n ? ['#2a2f6a', '#3a2056', '#1f3f5a', '#4a2a2a'] : ['#f2c14e', '#e0574a', '#3a7bd5', '#5cb85c', '#9b59b6'];
      for (let k = 0; k < 3; k++) { const rr = r * (1 - k * 0.3), N = 12 - k * 4; for (let q = 0; q < N; q++) { const a0 = q / N * Math.PI * 2, a1 = (q + 1) / N * Math.PI * 2, ri = rr * 0.7; s += `<path d="M${cx + Math.cos(a0) * ri},${cy + Math.sin(a0) * ri} L${cx + Math.cos(a0) * rr},${cy + Math.sin(a0) * rr} A${rr},${rr} 0 0 1 ${cx + Math.cos(a1) * rr},${cy + Math.sin(a1) * rr} L${cx + Math.cos(a1) * ri},${cy + Math.sin(a1) * ri} A${ri},${ri} 0 0 0 ${cx + Math.cos(a0) * ri},${cy + Math.sin(a0) * ri}Z" fill="${cols[Math.floor(R() * cols.length)]}" stroke="${PB}" stroke-width="5" opacity=".9"/>`; } }
      return s;
    }
    S.fond = (m, v) => {
      const n = m === 'nuit';
      // fond : verrière de verres irréguliers sombres, sertis de plomb
      const R = ISO.rng(21); let s = `<svg width="1080" height="2400" style="position:absolute"><rect width="1080" height="2400" fill="${PB}"/>`;
      const cols = n ? ['#10183a', '#16204a', '#1a1438', '#0f2236', '#1c1a40'] : ['#1f4a5a', '#2a3a6a', '#5a2a3a', '#2f5a3a', '#6a4a1f', '#3a2a5a'];
      const W = 120, H = 110, g = [];
      for (let y = 0; y <= 22; y++) { g.push([]); for (let x = 0; x <= 10; x++) g[y].push([x * W + (x > 0 && x < 10 ? (R() - 0.5) * 60 : 0) - 30, y * H + (y > 0 ? (R() - 0.5) * 50 : 0)]); }
      for (let y = 0; y < 22; y++) for (let x = 0; x < 10; x++) { const q = [g[y][x], g[y][x + 1], g[y + 1][x + 1], g[y + 1][x]]; const c = cols[Math.floor(R() * cols.length)];
        s += `<path d="M${q.map(p => p.join(',')).join('L')}Z" fill="${c}" stroke="${PB}" stroke-width="8" stroke-linejoin="round"/><path d="M${q.map(p => p.join(',')).join('L')}Z" fill="url(#verreF)" />`; }
      s = s.replace('<rect', `<defs><linearGradient id="verreF" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#fff" stop-opacity="${n ? 0.08 : 0.22}"/><stop offset="1" stop-color="#000" stop-opacity=".2"/></linearGradient></defs><rect`);
      if (v !== 'planche') s += rosace(540, 560, 230, n);
      return s + '</svg>';
    };
    S.iconW = 2.2;
    S.css = (m) => {
      const n = m === 'nuit';
      const glass = n ? 'linear-gradient(135deg,#2c3366,#1a1f44)' : 'linear-gradient(135deg,#fbf3dc,#efe0b8)';
      return `
      body { font-family: 'Cinzel', serif; color: ${n ? '#f1e6c8' : '#1a1720'}; font-weight: 700; }
      .statut { color: ${n ? '#f1e6c8' : '#1a1720'}; background: ${PB}; color: #f1e6c8; left: 0; right: 0; top: 0; height: 90px; padding: 0 60px; }
      .carte-haut { background: ${glass}; border: 10px solid ${PB}; border-radius: 100px 100px 24px 24px; box-shadow: inset 0 0 0 4px ${n ? '#5a4a20' : '#c9a24a'}; }
      .embleme { background: radial-gradient(circle at 35% 30%,#ff6a5a,#b0101a); border: 7px solid ${PB}; color: #fff3d0; box-shadow: 0 0 24px #ff6a5a88; }
      .tour-n { font-family: 'Cinzel Decorative'; font-size: 80px; }
      .res small { color: ${n ? '#9fd0ff' : '#1f6aa8'}; } .res .ic { color: ${n ? '#ffd24a' : '#a87a10'}; }
      .puce { background: ${glass}; border: 7px solid ${PB}; border-radius: 46px; font-size: 30px; padding: 0 24px; }
      .pt { border: 4px solid ${PB}; width: 34px; height: 34px; } .pt-crocs { background: #e0242a; } .pt-mur { background: #ffc21a; }
      .panneau { background: ${PB}; padding: 0 30px; }
      .poignee { background: #c9a24a; }
      .consigne { background: ${glass}; border-radius: 18px; padding: 26px 34px; font-size: 44px; line-height: 1.4; box-shadow: inset 0 0 0 4px ${n ? '#5a4a20' : '#c9a24a'}; min-height: 0; }
      .boutons { gap: 22px; margin-top: 40px; }
      .btn { background: ${glass}; border-radius: 100px 100px 14px 14px; box-shadow: inset 0 0 0 4px ${n ? '#5a4a20' : '#c9a24a'}; font-size: 38px; height: 210px; }
      .btn .ic { color: ${n ? '#ffd24a' : '#7a2a10'}; }
      .btn.off { background: ${n ? '#1d2140' : '#8d8778'}; color: ${n ? '#5c6080' : '#4a463e'}; box-shadow: none; }
      .fin { background: radial-gradient(ellipse at 50% 30%,#ff4a4a,#a00a18 70%); color: #fff3d0; border-radius: 28px; box-shadow: inset 0 0 0 6px #c9a24a, 0 0 40px #ff2a2a66; font-family: 'Cinzel Decorative'; font-size: 66px; text-shadow: 0 3px 0 #5a0008; }
      .pl-titre { color: #f1e6c8; background: ${PB}; padding: 10px 20px; border-radius: 14px; } .pl-titre h1 { font-family: 'Cinzel Decorative'; font-size: 60px; } body.v-planche .pl-sec { background: ${PB}; padding: 4px 16px; border-radius: 8px; } .pl-sec, .pl-lab { color: ${n ? '#f1e6c8' : '#f1e6c8'}; }
      body.v-planche .pl-lab { background: ${PB}; border-radius: 10px; }
      `;
    };
    STYLES['DB-004'] = S;
  })();

  // =====================================================================
  // DB-005 · Risographie : trois encres (rose fluo, bleu, jaune), trames, léger décalage du repérage.
  // =====================================================================
  (function () {
    const S = {
      num: 'DB-005', nom: 'Risographie', idee: 'Une affiche imprimée en trois encres : rose fluo, bleu, jaune, trames et repérage décalé.',
      fonts: GF(['Archivo+Black', 'Archivo:wght@500;700', 'Space+Mono:wght@700']),
      slabT: 0.14, waterDrop: 0.04,
      strata: [['#ff7a6a', 1]],
      col: { plaine: '#d7e36a', foret: '#5aa86a', colline: '#ffb648', montagne: '#b6aee6', eau: '#5a8be8', terre: '#ff7a6a', tronc: '#c2408a',
        feuille: '#2f8a6a', feuille2: '#4fae6a', roche: '#9b8ee0', neige: '#f5efe1', ecume: '#f5efe1', herbe2: '#7fae3a', tente: '#ffd84a', pierre: '#ffc2dc',
        murClair: '#f5efe1', bois: '#3b4fbf', or: '#ffd400', monture: '#ff8a5a', peau: '#ffc0b0', corne: '#f5efe1', metal: '#9fb6ff', plume: '#f5efe1',
        monstre: '#ff48b0', monstre2: '#ff8ad0', oeil: '#ffe800', gouffre: '#2b2f7f', roche2: '#8a7fd6', nuage: '#f5efe1', nuageSol: '#ffe9f2', colline2: '#ff9a3a' },
      clan: { crocs: { c: '#ff3b5c', d: '#c2185b' }, mur: { c: '#ffd400', d: '#e0a000' }, veil: { c: '#2b4fd8', d: '#1a2f9a' }, vents: { c: '#7fe0c0', d: '#2fa080', toit: '#7fe0c0' } }
    };
    const BLEU = '#2b3fbf';
    S.passes = [{ mode: 'fill', attr: '' }, { mode: 'line', attr: 'transform="translate(5,-3)"' }];
    S.defs = m => `<pattern id="tr1" width="9" height="9" patternUnits="userSpaceOnUse" patternTransform="rotate(15)"><circle cx="4.5" cy="4.5" r="1.9" fill="${BLEU}"/></pattern>
       <pattern id="tr2" width="8" height="8" patternUnits="userSpaceOnUse" patternTransform="rotate(15)"><circle cx="4" cy="4" r="2.9" fill="${BLEU}"/></pattern>
       <pattern id="tr3" width="8" height="8" patternUnits="userSpaceOnUse" patternTransform="rotate(75)"><circle cx="4" cy="4" r="2.2" fill="#ff48b0"/></pattern>` + halos('#ffe800', '#ff48b0');
    function c0(c, ctx) { return ctx.night ? mix(c, '#2b3fbf', 0.55) : c; }
    S.face = (d, f, lam, role, ctx) => {
      if (S.mode === 'line') { if (f.k === 'ecume' || f.k === 'herbe' || f.k === 'anneau' || (f.round && role !== 'top')) return ''; return `<path d="${d}" fill="none" stroke="${ctx.night ? '#ff48b0' : BLEU}" stroke-opacity=".8" stroke-width="2.2" stroke-linejoin="round"/>`; }
      if (f.k === 'ecume' || f.k === 'herbe') return `<path d="${d}" fill="${ctx.night ? '#ffe800' : BLEU}" opacity=".7"/>`;
      let c = f.k === 'nuage' ? (ctx.night ? '#5a4fa0' : '#ffe9f2') : c0(f.c, ctx);
      let s = `<path d="${d}" fill="${c}"/>`;
      if (role === 'right') s += `<path d="${d}" fill="url(#tr2)" opacity="${ctx.night ? 0.5 : 0.8}" style="mix-blend-mode:multiply"/>`;
      else if (role === 'left') s += `<path d="${d}" fill="url(#tr1)" opacity="${ctx.night ? 0.4 : 0.55}" style="mix-blend-mode:multiply"/>`;
      if (f.k === 'eau' && role === 'top') s += `<path d="${d}" fill="url(#tr3)" opacity=".35"/>`;
      return s;
    };
    S.ball = (cx, cy, r, f, ctx) => {
      if (S.mode === 'line') return f.k === 'oeil' ? '' : `<circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="${ctx.night ? '#ff48b0' : BLEU}" stroke-opacity=".8" stroke-width="2.2"/>`;
      if (f.k === 'oeil') return `<circle cx="${cx}" cy="${cy}" r="${r * 1.3}" fill="${f.c}"/>`;
      const c = f.k === 'nuage' ? (ctx.night ? '#5a4fa0' : '#ffe9f2') : (f.k === 'monstre' || f.k === 'brume') ? f.c : c0(f.c, ctx);
      return `<circle cx="${cx}" cy="${cy}" r="${r}" fill="${c}"/><path d="M${cx - r * 0.2},${cy + r} A${r},${r} 0 0 0 ${cx + r},${cy - r * 0.1} A${r * 1.2},${r * 1.2} 0 0 1 ${cx - r * 0.2},${cy + r}Z" fill="url(#tr2)" opacity=".6" style="mix-blend-mode:multiply"/>`;
    };
    S.line = (A, B, w, f, ctx) => S.mode === 'line' ? '' : `<line x1="${A[0]}" y1="${A[1]}" x2="${B[0]}" y2="${B[1]}" stroke="${ctx.night ? '#ffe800' : f.c}" stroke-width="${Math.max(3, w)}" stroke-linecap="round"/>`;
    S.afterAll = (cam, sc, ctx, scene) => S.mode === 'line' ? '' : lueurs(cam, sc, ctx, scene, '#ffe800', 1.2, 0.9);
    S.fond = (m, v) => {
      const n = m === 'nuit';
      return `<div style="position:absolute;inset:0;background:${n ? '#1f2a7a' : '#f5efe1'}"></div>` +
        `<svg width="1080" height="2400" style="position:absolute"><defs><pattern id="ft" width="14" height="14" patternUnits="userSpaceOnUse" patternTransform="rotate(30)"><circle cx="7" cy="7" r="${n ? 2.4 : 1.6}" fill="${n ? '#ff48b0' : '#ff48b0'}" opacity="${n ? 0.35 : 0.5}"/></pattern></defs>
         <circle cx="880" cy="760" r="${v === 'planche' ? 0 : 190}" fill="${n ? '#ffe800' : '#ffd400'}" opacity="${n ? 0.95 : 0.9}"/>${n ? `<circle cx="820" cy="720" r="${v === 'planche' ? 0 : 170}" fill="#1f2a7a"/>` : ''}
         <rect width="1080" height="2400" fill="url(#ft)"/></svg>` + grain(n ? 0.35 : 0.45, 0.75);
    };
    S.dessus = (m, v) => grain(0.25, 1.4);
    S.iconW = 2.6;
    S.css = (m) => {
      const n = m === 'nuit';
      const pap = n ? '#283595' : '#f5efe1', enc = n ? '#ffe800' : BLEU;
      return `
      body { font-family: 'Archivo', sans-serif; font-weight: 700; color: ${enc}; }
      .statut { font-family: 'Space Mono'; color: ${enc}; }
      .carte-haut { background: ${pap}; border: 5px solid ${enc}; box-shadow: 14px 12px 0 #ff48b0; border-radius: 0; }
      .embleme { background: #ff3b5c; color: ${n ? '#283595' : '#f5efe1'}; border-radius: 0; transform: rotate(-4deg); box-shadow: 6px 6px 0 ${enc}; }
      .tour-l { font-family: 'Space Mono'; text-transform: uppercase; } .tour-n { font-family: 'Archivo Black'; font-size: 88px; }
      .res b { font-family: 'Archivo Black'; font-weight: 400; } .res small { font-family: 'Space Mono'; color: #ff48b0; } .res .ic { color: #ff48b0; }
      .puce { background: ${pap}; border: 4px solid ${enc}; border-radius: 0; font-size: 29px; padding: 0 22px; box-shadow: 8px 6px 0 #ff48b0; text-transform: uppercase; }
      .pt { border-radius: 0; } .pt-crocs { background: #ff3b5c; } .pt-mur { background: #ffd400; outline: 3px solid ${enc}; }
      .panneau { background: ${n ? '#283595' : '#ffd400'}; border-top: 6px solid ${enc}; }
      .panneau::after { content:''; position:absolute; inset:0; background: radial-gradient(${n ? '#ff48b0' : '#ff48b0'} 2px, transparent 2.6px) 0 0/16px 16px; opacity: .18; pointer-events:none; }
      .poignee { background: ${enc}; border-radius: 0; height: 12px; }
      .consigne { font-family: 'Archivo Black'; font-weight: 400; font-size: 52px; line-height: 1.25; color: ${enc}; }
      .btn { background: ${pap}; border: 5px solid ${enc}; border-radius: 0; box-shadow: 10px 8px 0 #ff48b0; text-transform: uppercase; font-size: 36px; }
      .btn.off { box-shadow: none; border-style: dotted; opacity: .7; }
      .fin { background: #e0144a; color: ${n ? '#ffe800' : '#f5efe1'}; border: 6px solid ${enc}; box-shadow: 14px 12px 0 ${enc}; border-radius: 0; font-family: 'Archivo Black'; font-size: 80px; text-transform: uppercase; letter-spacing: -1px; }
      .pl-titre h1 { font-family: 'Archivo Black'; } .pl-sec { font-family: 'Space Mono'; } .pl-lab { font-family: 'Space Mono'; font-size: 24px; }
      `;
    };
    STYLES['DB-005'] = S;
  })();

  // =====================================================================
  // DB-007 · Art déco : affiche de voyage des années trente, dégradés aérographiés, filets d'or, soleil rayonnant.
  // =====================================================================
  (function () {
    const S = {
      num: 'DB-007', nom: 'Art déco', idee: 'Une affiche de voyage des années trente : soleil rayonnant, dégradés lisses, filets d’or, géométrie.',
      fonts: GF(['Limelight', 'Josefin+Sans:wght@600;700']),
      slabT: 0.2, waterDrop: 0.05,
      strata: [['#1d3a4a', 0.5], ['#2a5a64', 0.5]],
      col: { plaine: '#9cc49a', foret: '#2f7a6a', colline: '#e3b77a', montagne: '#c9b8c8', eau: '#2a7a9a', terre: '#2a5a64', tronc: '#5a3a2a',
        feuille: '#1f5f55', feuille2: '#2f8a72', roche: '#a99ab8', neige: '#fbf2df', ecume: '#c9a24a', herbe2: '#7aa87a', tente: '#efe3c6', pierre: '#efe3c6',
        murClair: '#f4ead2', bois: '#3a2a20', or: '#d9b24a', monture: '#c98a5a', peau: '#f0cfa8', corne: '#f4ead2', metal: '#d9b24a', plume: '#f4ead2',
        monstre: '#3a4a8a', monstre2: '#7a8ad0', oeil: '#ffe27a', gouffre: '#0f1626', roche2: '#8a7a9a', nuage: '#f4ead2', nuageSol: '#e8dcc0', colline2: '#d9a868' },
      clan: { crocs: { c: '#d9533a', d: '#8a2a1c' }, mur: { c: '#e8b830', d: '#9a7410' }, veil: { c: '#3a4fa8', d: '#1f2a6a' }, vents: { c: '#e8f0ea', d: '#8aa0a0', toit: '#4fb0a0' } }
    };
    const OR = '#d9b24a';
    S.tree = (pc, x, y, s, S2, R) => { pc.cyl(x, y, 0, 0.06 * s, 0.025 * s, 6, S2.col.tronc, 'bois'); pc.cone(x, y, 0.04 * s, 0.5 * s, 0.085 * s, 10, S2.col.feuille, 'feuille'); };
    function grad(ctx, c, role, k) {
      ctx.cache = ctx.cache || {}; const id = 'g' + (c + role + (k || '')).replace(/[^a-z0-9]/gi, '');
      if (!ctx.cache[id]) {
        ctx.cache[id] = 1;
        const a = role === 'top' ? mix(c, '#fff8e8', 0.28) : role === 'left' ? mix(c, '#fff8e8', 0.1) : mul(c, 0.7);
        const b = role === 'top' ? c : role === 'left' ? mul(c, 0.8) : mul(c, 0.45);
        return [id, `<defs><linearGradient id="${id}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="${a}"/><stop offset="1" stop-color="${b}"/></linearGradient></defs>`];
      }
      return [id, ''];
    }
    function nc(c, ctx) { return ctx.night ? mul(mix(c, '#14204a', 0.55), 0.75) : c; }
    S.defs = m => `<pattern id="fil" width="10" height="10" patternUnits="userSpaceOnUse"><line x1="0" y1="5" x2="10" y2="5" stroke="${OR}" stroke-width="1.2" stroke-opacity=".55"/></pattern>
                   <pattern id="filv" width="8" height="8" patternUnits="userSpaceOnUse"><line x1="4" y1="0" x2="4" y2="8" stroke="#fff" stroke-width="1.4" stroke-opacity=".18"/></pattern>` + halos('#ffd27a', '#ffe27a');
    S.face = (d, f, lam, role, ctx) => {
      if (f.k === 'ecume') return `<path d="${d}" fill="${OR}"/>`;
      if (f.k === 'herbe') return '';
      let c = f.k === 'nuage' ? (ctx.night ? '#2a3560' : f.c) : nc(f.c, ctx);
      const [id, def] = grad(ctx, c, role);
      const gold = ['mur', 'toit', 'clan', 'tente', 'pierre', 'nuage', 'neige', 'metal'].includes(f.k) || (f.k === 'socle' && role !== 'top');
      let s = def + `<path d="${d}" fill="url(#${id})" stroke="${gold ? OR : 'none'}" stroke-width="1.6" stroke-linejoin="round"/>`;
      if (f.k === 'eau' && role === 'top') s += `<path d="${d}" fill="url(#fil)"/>`;
      if ((f.k === 'feuille' || f.k === 'roche') && role !== 'top') s += `<path d="${d}" fill="url(#filv)"/>`;
      if (f.k === 'terrain' && role === 'top') s += `<path d="${d}" fill="none" stroke="${OR}" stroke-opacity=".5" stroke-width="1.2"/>`;
      return s;
    };
    S.ball = (cx, cy, r, f, ctx) => {
      if (f.k === 'oeil') return `<circle cx="${cx}" cy="${cy}" r="${r * 1.2}" fill="${f.c}"/>`;
      if (f.k === 'nuage') { // nuage déco : demi-disques en gradins
        const c = ctx.night ? '#2a3560' : '#f4ead2';
        return `<path d="M${cx - r},${cy + r * 0.3} A${r},${r} 0 0 1 ${cx + r},${cy + r * 0.3}Z" fill="${c}" stroke="${OR}" stroke-width="1.8"/><path d="M${cx - r * 0.6},${cy + r * 0.3} A${r * 0.6},${r * 0.6} 0 0 1 ${cx + r * 0.6},${cy + r * 0.3}" fill="none" stroke="${OR}" stroke-width="1.2"/>`;
      }
      const c = nc(f.c, ctx); const [id, def] = grad(ctx, c, 'left', 'b');
      return def + `<circle cx="${cx}" cy="${cy}" r="${r}" fill="url(#${id})" stroke="${OR}" stroke-width="1.2"/>`;
    };
    S.line = (A, B, w, f, ctx) => `<line x1="${A[0]}" y1="${A[1]}" x2="${B[0]}" y2="${B[1]}" stroke="${f.k === 'bois' ? OR : nc(f.c, ctx)}" stroke-width="${Math.max(2.5, w)}" stroke-linecap="round"/>`;
    S.afterAll = (cam, sc, ctx, scene) => lueurs(cam, sc, ctx, scene, '#ffd27a', 1.2, 0.95);
    S.fond = (m, v) => {
      const n = m === 'nuit';
      let s = `<svg width="1080" height="2400" style="position:absolute"><defs><linearGradient id="ciel" x1="0" y1="0" x2="0" y2="1">${n ? '<stop offset="0" stop-color="#0c1430"/><stop offset=".6" stop-color="#1a2a5a"/><stop offset="1" stop-color="#24366a"/>' : '<stop offset="0" stop-color="#f6d9b0"/><stop offset=".55" stop-color="#f3c79a"/><stop offset="1" stop-color="#e9a982"/>'}</linearGradient></defs><rect width="1080" height="2400" fill="url(#ciel)"/>`;
      const cx = 540, cy = v === 'planche' ? -200 : 600;
      for (let q = 0; q < 36; q++) { const a = q / 36 * Math.PI * 2, b = (q + 0.5) / 36 * Math.PI * 2; s += `<path d="M${cx},${cy} L${cx + Math.cos(a) * 2200},${cy + Math.sin(a) * 2200} L${cx + Math.cos(b) * 2200},${cy + Math.sin(b) * 2200}Z" fill="${n ? '#ffffff' : '#fff6e0'}" opacity="${n ? 0.035 : 0.28}"/>`; }
      if (v !== 'planche') { s += `<circle cx="${cx}" cy="${cy}" r="190" fill="${n ? '#e8e0c0' : '#fff1cf'}" opacity="${n ? 0.9 : 1}"/>`; for (let k = 1; k <= 3; k++) s += `<circle cx="${cx}" cy="${cy}" r="${190 + k * 34}" fill="none" stroke="${OR}" stroke-width="${4 - k}" opacity=".8"/>`; if (n) s += `<circle cx="${cx + 70}" cy="${cy - 40}" r="165" fill="#16244e"/>`; }
      if (n) s += etoiles(50, 1400, '#f4e6b8').replace('<svg width="1080" height="2400" style="position:absolute">', '').replace('</svg>', '');
      return s + '</svg>';
    };
    S.iconW = 2;
    S.css = (m) => {
      const n = m === 'nuit';
      const bleu = '#14213d', creme = '#f4ead2';
      const step = 'clip-path: polygon(28px 0, calc(100% - 28px) 0, 100% 28px, 100% calc(100% - 28px), calc(100% - 28px) 100%, 28px 100%, 0 calc(100% - 28px), 0 28px);';
      return `
      body { font-family: 'Josefin Sans', sans-serif; font-weight: 700; color: ${creme}; }
      .statut { color: ${n ? creme : bleu}; }
      .carte-haut { background: linear-gradient(${bleu},#1f3058); ${step} box-shadow: inset 0 0 0 5px ${OR}, inset 0 0 0 12px ${bleu}, inset 0 0 0 14px ${OR}; }
      .embleme { background: radial-gradient(circle at 50% 35%,#e86a4a,#a8341f); border: 5px solid ${OR}; color: ${creme}; }
      .tour-l { font-family: 'Josefin Sans'; letter-spacing: 6px; text-transform: uppercase; font-size: 32px; color: ${OR}; } .tour-n { font-family: 'Limelight'; font-size: 86px; }
      .res b { font-family: 'Limelight'; font-weight: 400; } .res small { color: ${OR}; } .res .ic { color: ${OR}; } .menu .ic { color: ${OR}; }
      .puce { background: ${bleu}; border: 3px solid ${OR}; border-radius: 0; ${step.replace(/28px/g, '18px')} font-size: 34px; letter-spacing: 1px; }
      .pt { border: 3px solid ${OR}; transform: rotate(45deg); border-radius: 0; width: 26px; height: 26px; } .pt-crocs { background: #d9533a; } .pt-mur { background: #e8b830; }
      .panneau { background: linear-gradient(#14213d,#0f1a30); border-top: 6px solid ${OR}; }
      .panneau::before { content:''; position:absolute; left:0; right:0; top: 14px; border-top: 2px solid ${OR}; }
      .poignee { background: ${OR}; height: 10px; width: 160px; border-radius: 0; transform: skewX(-30deg); }
      .consigne { font-size: 46px; letter-spacing: 1px; text-align: center; }
      .btn { background: linear-gradient(#22345e,#182748); ${step.replace(/28px/g, '22px')} box-shadow: inset 0 0 0 3px ${OR}; font-size: 34px; letter-spacing: 3px; text-transform: uppercase; }
      .btn .ic { color: ${OR}; } .btn.off { color: #6a7590; box-shadow: inset 0 0 0 2px #4a5570; } .btn.off .ic { color: #6a7590; }
      .fin { background: linear-gradient(#f2d27a,#c9962e 60%,#a87a1a); color: ${bleu}; ${step} font-family: 'Limelight'; font-size: 74px; letter-spacing: 4px; text-transform: uppercase; box-shadow: inset 0 0 0 5px ${bleu}, inset 0 0 0 8px #f6e2a8; }
      .fin .ic { color: ${bleu}; }
      .pl-titre { color: ${n ? creme : bleu}; } .pl-titre h1 { font-family: 'Limelight'; } .pl-sec { color: ${bleu}; letter-spacing: 6px; } .pl-lab { color: ${bleu}; font-size: 26px; }
      `;
    };
    STYLES['DB-007'] = S;
  })();

  // =====================================================================
  // DB-009 · Aquarelle : lavis transparents sur papier grain torchon, contours au crayon.
  // =====================================================================
  (function () {
    const S = {
      num: 'DB-009', nom: 'Aquarelle', idee: 'Un carnet de voyage peint : lavis transparents, crayon léger, papier grain torchon.',
      fonts: GF(['Caveat:wght@600;700', 'Nunito:wght@600;800']),
      slabT: 0.12, waterDrop: 0.04,
      strata: [['#c9a27c', 1]],
      col: { plaine: '#b9d08a', foret: '#86ab78', colline: '#e7bf8f', montagne: '#b2aec4', eau: '#86bede', terre: '#c9a27c', tronc: '#8a6a50',
        feuille: '#5f9a6e', feuille2: '#7fb67f', roche: '#a7a2bd', neige: '#fbfaf5', ecume: '#ffffff', herbe2: '#8fb46a', tente: '#efe0c4', pierre: '#e8ddcb',
        murClair: '#f7efe0', bois: '#7a5a44', or: '#e8b84a', monture: '#c99a6a', peau: '#f2cfb0', corne: '#f7efe0', metal: '#c8ced8', plume: '#ffffff',
        monstre: '#6a6fb8', monstre2: '#a4a8e0', oeil: '#e6ff7a', gouffre: '#2a2438', roche2: '#9d97b0', nuage: '#ffffff', nuageSol: '#f2efe8', colline2: '#ddb07e' },
      clan: { crocs: { c: '#e0533f', d: '#a8352a' }, mur: { c: '#f0bf3a', d: '#b98a1a' }, veil: { c: '#4a63c8', d: '#2f3f8a' }, vents: { c: '#f4f1ea', d: '#9aa8b0', toit: '#6cc4b4' } }
    };
    S.tree = (pc, x, y, s, S2, R) => { pc.cyl(x, y, 0, 0.12 * s, 0.025 * s, 6, S2.col.tronc, 'bois'); pc.ball(x, y, 0.22 * s, 0.13 * s, S2.col.feuille, 'feuille'); pc.ball(x + 0.04, y - 0.05, 0.3 * s, 0.08 * s, S2.col.feuille2, 'feuille'); };
    S.defs = m => `<filter id="lavis" x="-5%" y="-5%" width="110%" height="110%"><feTurbulence type="fractalNoise" baseFrequency="0.035" numOctaves="3" seed="8" result="t"/><feDisplacementMap in="SourceGraphic" in2="t" scale="9" result="d"/>
        <feTurbulence type="fractalNoise" baseFrequency="0.6" numOctaves="2" seed="2" result="g"/><feColorMatrix in="g" type="matrix" values="0 0 0 0 0  0 0 0 0 0  0 0 0 0 0  0 0 0 -0.8 1.3" result="ga"/><feComposite in="d" in2="ga" operator="in"/></filter>
        <filter id="crayon"><feTurbulence type="fractalNoise" baseFrequency="0.05" numOctaves="1" seed="12"/><feDisplacementMap in="SourceGraphic" scale="3"/></filter>` + halos('#ffc46a', '#e6ff7a');
    S.passes = [{ mode: 'wash', attr: 'filter="url(#lavis)"' }, { mode: 'pencil', attr: 'filter="url(#crayon)" opacity=".55"' }];
    function nc(c, ctx) { return ctx.night ? mul(mix(c, '#232a5a', 0.4), 0.72) : c; }
    S.face = (d, f, lam, role, ctx) => {
      const pen = ctx.night ? '#0e1230' : '#4a4038';
      if (S.mode === 'pencil') { if (f.k === 'ecume' || f.k === 'herbe' || f.round || f.k === 'anneau') return ''; return `<path d="${d}" fill="none" stroke="${pen}" stroke-width="1.3"/>`; }
      if (f.k === 'ecume') return `<path d="${d}" fill="#fff" opacity=".8"/>`;
      if (f.k === 'herbe') return `<path d="${d}" fill="${nc(f.c, ctx)}" opacity=".6"/>`;
      const c = f.k === 'nuage' ? (ctx.night ? '#4a5590' : '#fdfcf8') : nc(f.c, ctx);
      const sh = role === 'top' ? c : role === 'left' ? mul(c, 0.9) : mul(mix(c, '#3a3f80', 0.25), 0.78);
      return `<path d="${d}" fill="${sh}" fill-opacity=".88" stroke="${mul(sh, 0.8)}" stroke-opacity=".5" stroke-width="2.5" stroke-linejoin="round"/>`;
    };
    S.ball = (cx, cy, r, f, ctx) => {
      if (S.mode === 'pencil') return (f.k === 'oeil' || f.k === 'nuage' || f.k === 'feuille') ? '' : `<circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="${ctx.night ? '#0e1230' : '#4a4038'}" stroke-width="1.2"/>`;
      if (f.k === 'oeil') return `<circle cx="${cx}" cy="${cy}" r="${r * 1.3}" fill="${f.c}"/>`;
      const c = f.k === 'nuage' ? (ctx.night ? '#4a5590' : '#ffffff') : (f.k === 'monstre' || f.k === 'brume') && ctx.night ? f.c : nc(f.c, ctx);
      const dk = f.k === 'nuage' ? (ctx.night ? '#36406e' : '#dfe6f0') : mul(mix(c, '#3a3f80', 0.25), 0.78);
      return `<circle cx="${cx}" cy="${cy}" r="${r}" fill="${c}" fill-opacity=".9"/><path d="M${cx - r * 0.5},${cy + r * 0.85} A${r},${r} 0 0 0 ${cx + r},${cy} A${r * 1.3},${r * 1.3} 0 0 1 ${cx - r * 0.5},${cy + r * 0.85}Z" fill="${dk}" fill-opacity=".75"/>`;
    };
    S.line = (A, B, w, f, ctx) => S.mode === 'pencil' ? `<line x1="${A[0]}" y1="${A[1]}" x2="${B[0]}" y2="${B[1]}" stroke="#4a4038" stroke-width="1.2"/>` : `<line x1="${A[0]}" y1="${A[1]}" x2="${B[0]}" y2="${B[1]}" stroke="${nc(f.c, ctx)}" stroke-width="${Math.max(2.5, w)}" stroke-linecap="round"/>`;
    S.afterAll = (cam, sc, ctx, scene) => S.mode === 'pencil' ? '' : lueurs(cam, sc, ctx, scene, '#ffc46a', 1.3, 1);
    function papier(n) {
      return `<svg width="1080" height="2400" style="position:absolute;left:0;top:0"><filter id="pap"><feTurbulence type="fractalNoise" baseFrequency="0.02 0.03" numOctaves="4" seed="5"/><feColorMatrix values="0 0 0 0 ${n ? 0.15 : 0.93}  0 0 0 0 ${n ? 0.18 : 0.9}  0 0 0 0 ${n ? 0.33 : 0.84}  0 0 0 0.45 0"/></filter>
        <rect width="1080" height="2400" fill="${n ? '#1d2448' : '#faf6ec'}"/><rect width="1080" height="2400" filter="url(#pap)"/></svg>`;
    }
    S.fond = (m, v) => {
      const n = m === 'nuit';
      let s = papier(n);
      s += `<svg width="1080" height="2400" style="position:absolute"><filter id="lv2"><feTurbulence type="fractalNoise" baseFrequency="0.012" numOctaves="3" seed="1"/><feDisplacementMap in="SourceGraphic" scale="60"/><feGaussianBlur stdDeviation="6"/></filter>
            <ellipse cx="540" cy="${v === 'planche' ? 300 : 900}" rx="640" ry="520" fill="${n ? '#3a4a9a' : '#cfe2f0'}" opacity="${n ? 0.55 : 0.7}" filter="url(#lv2)"/>
            ${v !== 'planche' ? `<ellipse cx="330" cy="560" rx="200" ry="70" fill="${n ? '#5a6ab0' : '#f3d6c0'}" opacity=".5" filter="url(#lv2)"/>` : ''}</svg>`;
      if (n) s += etoiles(40, 1300, '#fff3c4');
      return s + grain(0.2, 0.9);
    };
    S.iconW = 2.2;
    S.css = (m) => {
      const n = m === 'nuit';
      const pap = n ? '#262e5a' : '#fffdf7', enc = n ? '#f2eee4' : '#3b332c';
      const torn = `filter: url(#bord);`;
      return `
      body { font-family: 'Nunito', sans-serif; font-weight: 800; color: ${enc}; }
      .statut { color: ${enc}; font-family: 'Caveat'; font-size: 48px; }
      .carte-haut, .puce, .panneau, .btn, .fin { position: absolute; }
      .carte-haut { background: ${pap}; border-radius: 30px 46px 26px 40px / 40px 26px 46px 30px; box-shadow: 0 8px 0 ${n ? '#1a2044' : '#e6dccb'}, 0 14px 30px rgba(60,40,20,.12); }
      .embleme { background: radial-gradient(circle at 40% 35%,#f07a62,#c83a2a 70%); color: #fffdf7; border-radius: 48% 52% 46% 54%; }
      .tour-l { font-family: 'Caveat'; font-size: 46px; } .tour-n { font-family: 'Caveat'; font-size: 96px; }
      .res b { font-family: 'Caveat'; font-size: 84px; } .res small { font-family: 'Caveat'; font-size: 44px; color: ${n ? '#a8c8ff' : '#5a8a3a'}; } .res .ic { color: ${n ? '#ffd27a' : '#c08a2a'}; }
      .puces { position: absolute; } .puce { position: relative; background: ${pap}; border-radius: 40px 50px 44px 36px; font-size: 36px; box-shadow: 0 6px 0 ${n ? '#1a2044' : '#e6dccb'}; }
      .pt { border-radius: 46% 54% 50% 50%; } .pt-crocs { background: #e0533f; } .pt-mur { background: #f0bf3a; }
      .panneau { left: 0; right: 0; background: ${pap}; border-radius: 60px 80px 0 0 / 40px 30px 0 0; box-shadow: 0 -10px 40px rgba(60,40,20,.12); }
      .poignee { background: ${n ? '#6a74a8' : '#d8cbb4'}; }
      .consigne { font-family: 'Caveat'; font-size: 62px; line-height: 1.2; }
      .boutons { position: relative; height: 196px; } .btn { position: relative; background: ${n ? '#323b70' : '#f6ecd8'}; border-radius: 40% 46% 42% 48% / 30% 34% 30% 36%; font-family: 'Caveat'; font-size: 52px; gap: 0; }
      .btn .ic { color: ${n ? '#ffd27a' : '#a0602a'}; } .btn.off { background: transparent; border: 3px dashed ${n ? '#6a74a8' : '#cfc2aa'}; color: ${n ? '#6a74a8' : '#b9ac94'}; } .btn.off .ic { color: inherit; }
      .fin { position: relative; background: radial-gradient(ellipse at 40% 30%,#f2775f,#cf402e 75%); color: #fffdf7; border-radius: 120px 140px 110px 150px / 90px 110px 100px 120px; font-family: 'Caveat'; font-size: 96px; box-shadow: 0 10px 0 ${n ? '#151a38' : '#e6c8b8'}; }
      .pl-titre h1 { font-family: 'Caveat'; font-size: 80px; } .pl-sec { font-family: 'Caveat'; font-size: 44px; } .pl-lab { font-family: 'Caveat'; font-size: 36px; }
      `;
    };
    STYLES['DB-009'] = S;
  })();

  // =====================================================================
  // Styles rendus dans Blender : ici seulement leur fond et leur interface.
  // =====================================================================
  STYLES['DB-001'] = {
    num: 'DB-001', nom: 'Pâte à modeler', idee: 'Un plateau modelé à la main : formes dodues, matière mate et un peu brillante, traces de doigts.',
    fonts: GF(['Fredoka:wght@500;600;700']), iconW: 2.6,
    fond: (m, v) => m === 'nuit'
      ? `<div style="position:absolute;inset:0;background:radial-gradient(ellipse at 50% 40%,#3a3f7a,#1c1f45 75%)"></div>` + etoiles(60, 1500, '#fff2c0')
      : `<div style="position:absolute;inset:0;background:radial-gradient(ellipse at 50% 38%,#fff3dc,#ffd9b0 55%,#f6b98f)"></div>`,
    css: (m) => { const n = m === 'nuit'; const pate = n ? '#3c4380' : '#fff4e2', enc = n ? '#fff0dc' : '#4a2c1c';
      const puffy = (c, d) => `background: ${c}; box-shadow: inset 0 -12px 0 ${d}, inset 0 8px 10px rgba(255,255,255,.55), 0 10px 18px rgba(80,40,20,.22);`;
      return `body { font-family: 'Fredoka', sans-serif; font-weight: 600; color: ${enc}; }
      .statut { color: ${enc}; }
      .carte-haut { ${puffy(pate, n ? '#2c3266' : '#f1dcbc')} border-radius: 70px; }
      .embleme { ${puffy('#ee4433', '#b52a1e')} color: #fff4e2; }
      .tour-n { font-weight: 700; font-size: 82px; } .res b { font-weight: 700; } .res small { color: ${n ? '#a8b8ff' : '#58a83a'}; } .res .ic { color: ${n ? '#ffc83a' : '#e08a20'}; }
      .puce { ${puffy(pate, n ? '#2c3266' : '#f1dcbc')} border-radius: 50px; font-size: 36px; }
      .pt-crocs { background: #ee4433; box-shadow: inset 0 -4px 0 #b52a1e; } .pt-mur { background: #ffc61a; box-shadow: inset 0 -4px 0 #d08e00; }
      .panneau { ${puffy(pate, n ? '#2c3266' : '#f1dcbc')} border-radius: 80px 80px 0 0; }
      .poignee { background: ${n ? '#6a72b8' : '#e8caa4'}; height: 18px; border-radius: 9px; }
      .consigne { font-size: 50px; font-weight: 500; }
      .btn { ${puffy(n ? '#4a5296' : '#ffe2b8', n ? '#343b78' : '#f0c48a')} border-radius: 56px; font-size: 42px; }
      .btn .ic { color: ${n ? '#ffd27a' : '#c0602a'}; }
      .btn.off { ${puffy(n ? '#343a6c' : '#f1e6d6', n ? '#272c58' : '#e2d2bc')} color: ${n ? '#6c74a8' : '#b8a690'}; }
      .fin { ${puffy('#ee4433', '#b52a1e')} border-radius: 90px; color: #fff4e2; font-size: 78px; font-weight: 700; }
      .pl-titre h1 { font-weight: 700; } .pl-sec { font-weight: 700; color: ${enc}; } .pl-lab { font-size: 27px; }`; }
  };
  STYLES['DB-006'] = {
    num: 'DB-006', nom: 'Voxel', idee: 'Un monde en petits cubes, net comme un jouet de construction, lumière franche et ombres courtes.',
    fonts: GF(['Chakra+Petch:wght@600;700']), iconW: 2.6,
    fond: (m, v) => { const n = m === 'nuit'; const R = ISO.rng(4); let s = `<svg width="1080" height="2400" style="position:absolute"><defs><linearGradient id="cv" x1="0" y1="0" x2="0" y2="1">${n ? '<stop offset="0" stop-color="#0e1430"/><stop offset="1" stop-color="#2a2f63"/>' : '<stop offset="0" stop-color="#8fd0ff"/><stop offset="1" stop-color="#d8f0ff"/>'}</linearGradient></defs><rect width="1080" height="2400" fill="url(#cv)"/>`;
      if (!n && v !== 'planche') for (let q = 0; q < 7; q++) { const x = R() * 1000, y = 520 + R() * 900, w = 3 + Math.floor(R() * 4); for (let a = 0; a < w; a++) for (let b = 0; b < 2; b++) if (!(b === 1 && (a === 0 || a === w - 1))) s += `<rect x="${x + a * 28}" y="${y - b * 28}" width="28" height="28" fill="#fff" opacity=".85"/>`; }
      else for (let q = 0; q < 70; q++) s += `<rect x="${R() * 1080}" y="${R() * 1500}" width="${R() > .8 ? 8 : 5}" height="${R() > .8 ? 8 : 5}" fill="#fff6c0" opacity="${0.4 + R() * 0.6}"/>`;
      return s + '</svg>'; },
    css: (m) => { const n = m === 'nuit'; const p = n ? '#262b4e' : '#2e3550', enc = '#f2f4fa';
      const bloc = (c, l, d) => `background: ${c}; box-shadow: inset 8px 8px 0 ${l}, inset -8px -8px 0 ${d}, 0 8px 0 #11152a;`;
      return `body { font-family: 'Chakra Petch', sans-serif; font-weight: 700; color: ${enc}; }
      .statut { color: ${n ? enc : '#11152a'}; }
      .carte-haut { ${bloc(p, '#4a5376', '#1d2238')} border-radius: 0; }
      .embleme { ${bloc('#e23a2a', '#ff6a50', '#9a2218')} border-radius: 0; color: #fff; }
      .tour-l { text-transform: uppercase; letter-spacing: 3px; font-size: 32px; } .tour-n { font-size: 84px; }
      .res small { color: #8ee05a; } .res .ic { color: #ffcc33; } .menu .ic { color: #8fd0ff; }
      .puce { ${bloc(p, '#4a5376', '#1d2238')} border-radius: 0; font-size: 34px; }
      .pt { border-radius: 0; } .pt-crocs { background: #e23a2a; } .pt-mur { background: #f6c21a; }
      .panneau { ${bloc(p, '#4a5376', '#1d2238')} }
      .poignee { background: #5a6488; border-radius: 0; }
      .consigne { font-size: 46px; }
      .btn { ${bloc('#3e4870', '#5a6694', '#262d4c')} border-radius: 0; text-transform: uppercase; font-size: 36px; }
      .btn .ic { color: #ffcc33; } .btn.off { ${bloc('#2a304a', '#353c5a', '#1f2438')} color: #5f678a; } .btn.off .ic { color: #5f678a; }
      .fin { ${bloc('#2f8a24', '#5fb84a', '#1f5a14')} border-radius: 0; color: #fff; text-transform: uppercase; font-size: 74px; text-shadow: 0 5px 0 #1f5a14; }
      .pl-titre, .pl-sec, .pl-lab { color: ${n ? enc : '#11152a'}; } .pl-lab { font-size: 26px; }`; }
  };
  STYLES['DB-008'] = {
    num: 'DB-008', nom: 'Faïence', idee: 'Des pièces de céramique émaillée : blanc laiteux, bleu de cobalt, reflets brillants et filets d’or.',
    fonts: GF(['Playfair+Display:wght@600;800', 'Playfair+Display+SC:wght@700']), iconW: 2,
    fond: (m, v) => { const n = m === 'nuit'; const b = n ? '#16224a' : '#f4f1e8', c = n ? '#2a3c7a' : '#2a4fa8';
      // carreaux émaillés : motif original de quatre pétales et d'un losange, en bleu de cobalt
      return `<svg width="1080" height="2400" style="position:absolute"><defs><pattern id="az" width="180" height="180" patternUnits="userSpaceOnUse">
        <rect width="180" height="180" fill="${b}"/><rect x="2" y="2" width="176" height="176" fill="none" stroke="${c}" stroke-opacity=".18" stroke-width="2"/>
        <g transform="translate(90,90)" fill="${c}" fill-opacity="${n ? 0.35 : 0.16}">${[0, 90, 180, 270].map(a => `<path transform="rotate(${a})" d="M0,-12 C20,-30 22,-62 0,-78 C-22,-62 -20,-30 0,-12Z"/>`).join('')}<path d="M0,-14 L14,0 L0,14 L-14,0Z" fill-opacity="${n ? 0.5 : 0.3}"/></g>
        ${[[0, 0], [180, 0], [0, 180], [180, 180]].map(([x, y]) => `<path transform="translate(${x},${y})" d="M0,-26 Q8,-8 26,0 Q8,8 0,26 Q-8,8 -26,0 Q-8,-8 0,-26Z" fill="${c}" fill-opacity="${n ? 0.3 : 0.14}"/>`).join('')}</pattern>
        <radialGradient id="vg"><stop offset=".55" stop-color="${b}" stop-opacity="0"/><stop offset="1" stop-color="${n ? '#0a1230' : '#d6dbe8'}" stop-opacity=".9"/></radialGradient></defs>
        <rect width="1080" height="2400" fill="url(#az)"/><rect width="1080" height="2400" fill="url(#vg)"/></svg>`; },
    css: (m) => { const n = m === 'nuit'; const em = n ? 'linear-gradient(160deg,#24346e,#18245a)' : 'linear-gradient(160deg,#ffffff,#eef0f4)', enc = n ? '#f4f1e8' : '#1f3a8a', or = '#c9a24a';
      const glaze = `box-shadow: inset 0 3px 0 rgba(255,255,255,.9), inset 0 -6px 12px rgba(30,50,120,.18), 0 10px 24px rgba(20,30,80,.25);`;
      return `body { font-family: 'Playfair Display', serif; font-weight: 600; color: ${enc}; }
      .statut { color: ${enc}; }
      .carte-haut { background: ${em}; border: 6px solid #2a4fa8; outline: 2px solid ${or}; outline-offset: -14px; border-radius: 40px; ${glaze} }
      .embleme { background: radial-gradient(circle at 35% 30%,#e8584a,#a8241a); border: 5px solid ${or}; color: #fbf8f0; }
      .tour-l { font-family: 'Playfair Display SC'; } .tour-n { font-weight: 800; font-size: 84px; } .res b { font-weight: 800; } .res small { color: ${or}; } .res .ic { color: ${n ? or : '#2a4fa8'}; }
      .puce { background: ${em}; border: 4px solid #2a4fa8; border-radius: 46px; font-size: 34px; ${glaze} }
      .pt-crocs { background: #c8342a; border: 3px solid ${or}; } .pt-mur { background: #f0b42a; border: 3px solid ${or}; }
      .panneau { background: ${em}; border-top: 8px solid #2a4fa8; border-radius: 50px 50px 0 0; ${glaze} }
      .panneau::before { content:''; position:absolute; left:20px; right:20px; top:14px; height: 0; border-top: 2px solid ${or}; }
      .poignee { background: #2a4fa8; }
      .consigne { font-style: italic; font-size: 50px; }
      .btn { background: ${em}; border: 4px solid #2a4fa8; border-radius: 40px; font-family: 'Playfair Display SC'; font-size: 38px; ${glaze} }
      .btn.off { border-color: ${n ? '#4a5890' : '#aab6d6'}; color: ${n ? '#5a6898' : '#9aa8c8'}; box-shadow: none; }
      .fin { background: radial-gradient(ellipse at 50% 20%,#4a72d8,#1f3a8a 70%); color: #fbf8f0; border: 4px solid ${or}; border-radius: 60px; font-family: 'Playfair Display SC'; font-size: 74px; ${glaze} }
      .pl-titre, .pl-sec { color: ${enc}; } .pl-lab { font-style: italic; font-size: 28px; color: ${enc}; }`; }
  };
  STYLES['DB-010'] = {
    num: 'DB-010', nom: 'Feutrine', idee: 'Un plateau cousu main : feutre de laine, bords piqués, couleurs douces.',
    fonts: GF(['Baloo+2:wght@600;800']), iconW: 2.6,
    fond: (m, v) => { const n = m === 'nuit';
      return `<svg width="1080" height="2400" style="position:absolute"><filter id="laine"><feTurbulence type="fractalNoise" baseFrequency="1.2" numOctaves="3" seed="7"/><feColorMatrix values="0 0 0 0 ${n ? 0.3 : 1}  0 0 0 0 ${n ? 0.33 : 1}  0 0 0 0 ${n ? 0.5 : 1}  0 0 0 .35 0"/></filter>
        <rect width="1080" height="2400" fill="${n ? '#262a4a' : '#d9c7a8'}"/><rect width="1080" height="2400" filter="url(#laine)"/>
        <rect x="24" y="24" width="1032" height="2352" rx="40" fill="none" stroke="${n ? '#8890c0' : '#fff6e6'}" stroke-width="5" stroke-dasharray="22 16" opacity=".8"/></svg>`; },
    css: (m) => { const n = m === 'nuit'; const f = n ? '#3a4070' : '#f4ead8', enc = n ? '#f4ecdc' : '#4a3628', st = n ? '#9aa2d6' : '#b89a74';
      const cou = (c) => `outline: 4px dashed ${c}; outline-offset: -16px;`;
      const ombre = 'box-shadow: 0 8px 0 rgba(60,40,20,.25), 0 14px 20px rgba(60,40,20,.15);';
      return `body { font-family: 'Baloo 2', sans-serif; font-weight: 600; color: ${enc}; }
      .statut { color: ${enc}; }
      .carte-haut { background: ${f}; border-radius: 50px; ${cou(st)} ${ombre} }
      .embleme { background: #d8483a; color: #f4ead8; ${cou('#f4ead8')} outline-offset: -12px; }
      .tour-n { font-weight: 800; font-size: 84px; } .res b { font-weight: 800; } .res small { color: ${n ? '#a8b8ff' : '#6a8a3a'}; } .res .ic { color: ${n ? '#f0c050' : '#c0742a'}; }
      .puce { background: ${f}; border-radius: 50px; font-size: 36px; ${cou(st)} outline-offset: -10px; outline-width: 3px; ${ombre} }
      .pt-crocs { background: #d8483a; } .pt-mur { background: #f0be3a; }
      .panneau { background: ${f}; border-radius: 60px 60px 0 0; ${cou(st)} ${ombre} }
      .poignee { background: ${st}; }
      .consigne { font-size: 50px; }
      .btn { background: ${n ? '#4a5288' : '#ead6b4'}; border-radius: 44px; font-size: 42px; ${cou(n ? '#c0c6ee' : '#fff6e6')} outline-offset: -12px; ${ombre} }
      .btn .ic { color: ${n ? '#f0c050' : '#a8502a'}; } .btn.off { background: ${n ? '#30365c' : '#e6dccb'}; color: ${n ? '#6a70a0' : '#b0a08a'}; box-shadow: none; } .btn.off .ic { color: inherit; }
      .fin { background: #d8483a; color: #fff6e6; border-radius: 70px; font-size: 80px; font-weight: 800; ${cou('#fff6e6')} outline-offset: -18px; ${ombre} }
      .pl-titre h1 { font-weight: 800; } .pl-sec { font-weight: 800; color: ${enc}; } .pl-lab { font-size: 28px; color: ${enc}; }`; }
  };

  global.STYLES = STYLES;
  global.STY = { nuitDe, tons, lueurs, halos, GF };
})(window);
