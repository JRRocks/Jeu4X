// Moteur de dessin isométrique en SVG, commun aux styles dessinés de S6.2.
// Coordonnées du monde : x le long de i (monte vers la gauche), y le long de j (monte vers la droite), z vers le haut.
// Projection 2:1 du plateau (losange deux fois plus large que haut), comme Perspective.kt.
(function (global) {
  'use strict';

  // ---------- Couleurs ----------
  function hex2rgb(h) { h = h.replace('#', ''); if (h.length === 3) h = h.split('').map(c => c + c).join(''); return [0, 2, 4].map(k => parseInt(h.substr(k, 2), 16)); }
  function rgb2hex(c) { return '#' + c.map(v => Math.max(0, Math.min(255, Math.round(v))).toString(16).padStart(2, '0')).join(''); }
  function mix(a, b, t) { const A = hex2rgb(a), B = hex2rgb(b); return rgb2hex(A.map((v, k) => v + (B[k] - v) * t)); }
  function mul(a, f) { return rgb2hex(hex2rgb(a).map(v => v * f)); }
  function lum(a) { const c = hex2rgb(a).map(v => { v /= 255; return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4); }); return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]; }
  function contraste(a, b) { const l1 = lum(a), l2 = lum(b); return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05); }

  // ---------- Aléa reproductible ----------
  function rng(seed) { let s = seed >>> 0 || 1; return () => { s ^= s << 13; s >>>= 0; s ^= s >> 17; s ^= s << 5; s >>>= 0; return (s % 100000) / 100000; }; }

  // ---------- Géométrie ----------
  const V = norm([-0.612, -0.612, 0.5]);       // vers l'œil
  function norm(v) { const l = Math.hypot(v[0], v[1], v[2]) || 1; return v.map(c => c / l); }
  function dot(a, b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
  function newell(P) { let n = [0, 0, 0]; for (let k = 0; k < P.length; k++) { const p = P[k], q = P[(k + 1) % P.length]; n[0] += (p[1] - q[1]) * (p[2] + q[2]); n[1] += (p[2] - q[2]) * (p[0] + q[0]); n[2] += (p[0] - q[0]) * (p[1] + q[1]); } return norm(n); }

  function Camera(hw, X0, Y0, zs) {
    this.hw = hw; this.hh = hw / 2; this.X0 = X0; this.Y0 = Y0; this.zs = (zs || 1.2247) * hw;
  }
  Camera.prototype.p = function (x, y, z) { return [this.X0 + (y - x) * this.hw, this.Y0 - (x + y) * this.hh - z * this.zs]; };

  // Une « pièce » : un ensemble de faces avec une profondeur de tri.
  // face = {P: [[x,y,z]...], c: couleur, k: genre (terrain, eau, feuille, roche, mur, toit, clan, peau, bois, nuage, metal, neige, sombre, lueur)}
  function Piece(depth) { this.f = []; this.depth = depth; this.extra = []; }
  Piece.prototype.face = function (P, c, k, opt) {
    const n = newell(P);
    if (dot(n, V) <= 0.001 && !(opt && opt.both)) return this;
    this.f.push(Object.assign({ P, c, k, n }, opt || {}));
    return this;
  };
  // Prisme : base polygonale (x,y), de z0 à z1.
  Piece.prototype.prism = function (base, z0, z1, c, k, opt) {
    const N = base.length;
    // sens trigonométrique vu de dessus
    let area = 0; for (let q = 0; q < N; q++) { const a = base[q], b = base[(q + 1) % N]; area += a[0] * b[1] - b[0] * a[1]; }
    const B = area > 0 ? base : base.slice().reverse();
    const sides = [];
    for (let q = 0; q < N; q++) {
      const a = B[q], b = B[(q + 1) % N];
      sides.push([[a[0], a[1], z0], [b[0], b[1], z0], [b[0], b[1], z1], [a[0], a[1], z1]]);
    }
    // de l'arrière vers l'avant
    sides.sort((s, t) => (t[0][0] + t[0][1] + t[1][0] + t[1][1]) - (s[0][0] + s[0][1] + s[1][0] + s[1][1]));
    const ks = (opt && opt.side) || k, cs = (opt && opt.sideColor) || c;
    sides.forEach(s => this.face(s, cs, ks, opt));
    this.face(B.map(p => [p[0], p[1], z1]), c, k, opt);
    return this;
  };
  Piece.prototype.box = function (x, y, z, sx, sy, sz, c, k, opt) {
    return this.prism([[x - sx / 2, y - sy / 2], [x + sx / 2, y - sy / 2], [x + sx / 2, y + sy / 2], [x - sx / 2, y + sy / 2]], z, z + sz, c, k, opt);
  };
  function circle(x, y, r, n, rot) { const P = []; for (let q = 0; q < n; q++) { const t = (rot || 0) + q / n * Math.PI * 2; P.push([x + r * Math.cos(t), y + r * Math.sin(t)]); } return P; }
  Piece.prototype.cyl = function (x, y, z0, z1, r, n, c, k, opt) { return this.prism(circle(x, y, r, n || 10, opt && opt.rot), z0, z1, c, k, Object.assign({ round: (n || 10) >= 8 }, opt || {})); };
  // Pyramide / cône : base polygonale à z0, sommet (ax, ay, az).
  Piece.prototype.pyr = function (base, z0, apex, c, k, opt) {
    const N = base.length; const tri = [];
    for (let q = 0; q < N; q++) { const a = base[q], b = base[(q + 1) % N]; tri.push([[a[0], a[1], z0], [b[0], b[1], z0], apex]); }
    const cx = (base.reduce((u, p) => u + p[0], 0) / N + apex[0]) / 2, cy = (base.reduce((u, p) => u + p[1], 0) / N + apex[1]) / 2, cz = (z0 + apex[2]) / 2;
    tri.forEach(t => orientOut(t, [cx, cy, cz]));
    tri.sort((s, t) => (t[0][0] + t[0][1] + t[1][0] + t[1][1]) - (s[0][0] + s[0][1] + s[1][0] + s[1][1]));
    tri.forEach(t => this.face(t, c, k, opt));
    return this;
  };
  Piece.prototype.cone = function (x, y, z0, h, r, n, c, k, opt) { return this.pyr(circle(x, y, r, n || 10, opt && opt.rot), z0, [x, y, z0 + h], c, k, Object.assign({ round: (n || 10) >= 8 }, opt || {})); };
  // Tronc de cône
  Piece.prototype.frustum = function (x, y, z0, z1, r0, r1, n, c, k, opt) {
    n = n || 10; opt = Object.assign({ round: n >= 8 }, opt || {}); const A = circle(x, y, r0, n, opt && opt.rot), B = circle(x, y, r1, n, opt && opt.rot);
    const sides = [];
    for (let q = 0; q < n; q++) { const w = (q + 1) % n; sides.push([[A[q][0], A[q][1], z0], [A[w][0], A[w][1], z0], [B[w][0], B[w][1], z1], [B[q][0], B[q][1], z1]]); }
    sides.sort((s, t) => (t[0][0] + t[0][1] + t[1][0] + t[1][1]) - (s[0][0] + s[0][1] + s[1][0] + s[1][1]));
    sides.forEach(s => this.face(s, c, k, opt));
    this.face(B.map(p => [p[0], p[1], z1]), c, k, opt);
    return this;
  };
  // Boule : rendue comme disque ombré (le style choisit le rendu).
  Piece.prototype.ball = function (x, y, z, r, c, k, opt) { this.f.push(Object.assign({ ball: true, x, y, z, r, c, k, n: [0, 0, 1] }, opt || {})); return this; };
  // Trait (lance, mât) : du point A au point B.
  Piece.prototype.line = function (A, B, c, w, k, opt) { this.f.push(Object.assign({ line: true, A, B, c, w, k: k || 'bois', n: [0, 0, 1] }, opt || {})); return this; };
  // Polygone plat posé sur le sol (anneau, reflet) : dessiné tel quel.
  Piece.prototype.flat = function (P, c, k, opt) { this.f.push(Object.assign({ P, c, k, n: [0, 0, 1], flat: true }, opt || {})); return this; };
  // Drapeau : rectangle vertical dans le plan x = cst.
  Piece.prototype.flag = function (x, y, z, w, h, c, k) { this.f.push({ P: [[x, y, z], [x, y + w, z - h * 0.15], [x, y + w, z - h], [x, y, z - h * 0.85]], c, k: k || 'clan', n: norm([0, -1, 0.2]), both: true }); return this; };
  // Toit à deux pans, faîte le long de y (axe='y') ou de x.
  Piece.prototype.gable = function (x, y, z, sx, sy, h, c, k, axe) {
    const hx = sx / 2, hy = sy / 2;
    if (axe === 'x') {
      const r0 = [x - hx, y, z + h], r1 = [x + hx, y, z + h];
      const fs = [
        [[x - hx, y - hy, z], [x + hx, y - hy, z], r1, r0],
        [[x + hx, y + hy, z], [x - hx, y + hy, z], r0, r1],
        [[x - hx, y + hy, z], [x - hx, y - hy, z], r0],
        [[x + hx, y - hy, z], [x + hx, y + hy, z], r1]];
      fs.forEach(f => orientOut(f, [x, y, z + h / 3]));
      fs.sort((s, t) => avgD(t) - avgD(s)).forEach(f => this.face(f, c, (f.length === 3 ? 'mur' : k), f.length === 3 ? { pignon: true } : undefined));
    } else {
      const r0 = [x, y - hy, z + h], r1 = [x, y + hy, z + h];
      const fs = [
        [[x - hx, y - hy, z], [x - hx, y + hy, z], r1, r0],
        [[x + hx, y + hy, z], [x + hx, y - hy, z], r0, r1],
        [[x - hx, y - hy, z], [x + hx, y - hy, z], r0],
        [[x + hx, y + hy, z], [x - hx, y + hy, z], r1]];
      fs.forEach(f => orientOut(f, [x, y, z + h / 3]));
      fs.sort((s, t) => avgD(t) - avgD(s)).forEach(f => this.face(f, c, (f.length === 3 ? 'mur' : k), f.length === 3 ? { pignon: true } : undefined));
    }
    return this;
  };
  function orientOut(f, c) { const n = newell(f); let m = [0, 0, 0]; f.forEach(p => { m[0] += p[0] / f.length; m[1] += p[1] / f.length; m[2] += p[2] / f.length; }); if (dot(n, [m[0] - c[0], m[1] - c[1], m[2] - c[2]]) < 0) f.reverse(); }
  function avgD(f) { let s = 0; f.forEach(p => s += p[0] + p[1]); return s / f.length; }

  // ---------- Lumière ----------
  const L = norm([-0.35, -0.75, 1.0]);
  function lambert(n) { return Math.max(0, dot(n, L)); }
  // rôle simple : dessus, gauche (clair), droite (sombre)
  function role(n) { if (n[2] > 0.6) return 'top'; return (n[1] < n[0]) ? 'left' : 'right'; }

  // ---------- Modèles par défaut ----------
  // Chaque modèle reçoit (piece, x, y, S, R) : centre de la case, style, aléa. Le style peut remplacer n'importe lequel.
  const M = {};
  M.slab = function (pc, x, y, S, t, top) {
    const T = S.slabT, h = 0.5 * (S.slabInset || 1);
    const ztop = t === 'E' ? -(S.waterDrop || 0.06) : 0;
    const strata = S.strata || [[S.col.terre, 1]];
    let z = -T;
    // strates du socle
    strata.forEach(([c, part], q) => {
      const z1 = q === strata.length - 1 ? (t === 'E' ? -T * 0.25 : 0) : z + T * part;
      pc.box(x, y, z, 2 * h, 2 * h, z1 - z, c, 'socle');
      z = z1;
    });
    pc.box(x, y, t === 'E' ? -T * 0.25 : -0.0001, 2 * h, 2 * h, 0.0001, top, t === 'E' ? 'eau' : 'terrain');
    if (t === 'E') pc.box(x, y, -T * 0.25, 2 * h, 2 * h, T * 0.25 + ztop, top, 'eau');
  };
  M.tree = function (pc, x, y, s, S, R) {
    pc.cyl(x, y, 0, 0.1 * s, 0.03 * s, 6, S.col.tronc, 'bois');
    pc.cone(x, y, 0.07 * s, 0.32 * s, 0.13 * s, 7, S.col.feuille, 'feuille', { rot: R() * 3 });
    pc.cone(x, y, 0.2 * s, 0.26 * s, 0.1 * s, 7, S.col.feuille2 || S.col.feuille, 'feuille', { rot: R() * 3 });
  };
  M.forest = function (pcs, x, y, S, R) {
    const pts = [[-0.22, -0.2], [0.2, -0.22], [0, 0.02], [-0.24, 0.2], [0.22, 0.18], [0.02, 0.3], [0.3, -0.02]];
    pts.forEach(([a, b], q) => { const pc = new Piece(x + a + y + b); (S.tree || M.tree)(pc, x + a + (R() - 0.5) * 0.06, y + b + (R() - 0.5) * 0.06, 0.85 + R() * 0.35, S, R); pcs.push(pc); });
  };
  M.hill = function (pcs, x, y, S, R) {
    [[0.12, -0.12, 0.3, 0.16], [-0.16, 0.12, 0.24, 0.12]].forEach(([a, b, r, h]) => {
      const pc = new Piece(x + a + y + b);
      pc.pyr(circle(x + a, y + b, r, 7, R()), 0, [x + a + 0.03, y + b + 0.02, h], S.col.colline2 || mul(S.col.colline, 0.92), 'roche');
      pcs.push(pc);
    });
  };
  M.mountain = function (pcs, x, y, S, R) {
    [[0.15, 0.12, 0.2, 0.42], [-0.12, -0.08, 0.24, 0.62], [0.18, -0.2, 0.15, 0.3]].forEach(([a, b, r, h]) => {
      const pc = new Piece(x + a + y + b);
      const base = circle(x + a, y + b, r, 5, R() * 2);
      pc.pyr(base, 0, [x + a, y + b, h], S.col.roche, 'roche');
      // neige
      const k = 0.62; const sb = base.map(p => [x + a + (p[0] - x - a) * (1 - k), y + b + (p[1] - y - b) * (1 - k)]);
      pc.pyr(sb, h * k + 0.005, [x + a, y + b, h + 0.004], S.col.neige, 'neige');
      pcs.push(pc);
    });
  };
  M.waves = function (pcs, x, y, S, R) {
    const pc = new Piece(x + y + 0.6); pc.deco = true; const z = -(S.waterDrop || 0.06) + 0.002;
    [[-0.15, -0.1], [0.12, 0.16], [0.2, -0.18]].forEach(([a, b]) => {
      pc.flat([[x + a - 0.08, y + b, z], [x + a, y + b + 0.07, z], [x + a + 0.08, y + b, z], [x + a, y + b + 0.03, z]], S.col.ecume, 'ecume');
    });
    pcs.push(pc);
  };
  M.tuft = function (pcs, x, y, S, R) {
    const pc = new Piece(x + y + 0.55); pc.deco = true;
    for (let q = 0; q < 4; q++) { const a = (R() - 0.5) * 0.7, b = (R() - 0.5) * 0.7; pc.cone(x + a, y + b, 0, 0.05, 0.025, 3, S.col.herbe2 || mul(S.col.plaine, 0.85), 'herbe'); }
    pcs.push(pc);
  };
  M.house = function (pc, x, y, s, wall, roof, S, axe) {
    const w = 0.24 * s, d = 0.2 * s, h = 0.15 * s;
    pc.box(x, y, 0, axe === 'x' ? w : d, axe === 'x' ? d : w, h, wall, 'mur');
    pc.gable(x, y, h, (axe === 'x' ? w : d) * 1.15, (axe === 'x' ? d : w) * 1.15, 0.13 * s, roof, 'toit', axe);
  };
  M.village = function (pcs, x, y, S, R) {
    [[0.1, -0.08, 1], [-0.1, 0.1, 0.8]].forEach(([a, b, s]) => {
      const pc = new Piece(x + a + y + b);
      pc.cone(x + a, y + b, 0, 0.3 * s, 0.14 * s, 8, S.col.tente, 'tente');
      pcs.push(pc);
    });
  };
  M.ruine = function (pcs, x, y, S, R) {
    [[0.12, -0.1, 0.32], [-0.08, 0.12, 0.18], [0.15, 0.16, 0.1]].forEach(([a, b, h]) => {
      const pc = new Piece(x + a + y + b); pc.cyl(x + a, y + b, 0, h, 0.05, 8, S.col.pierre, 'pierre'); pcs.push(pc);
    });
    const pc = new Piece(x + y - 0.2); pc.box(x - 0.15, y - 0.12, 0, 0.22, 0.07, 0.05, S.col.pierre, 'pierre'); pcs.push(pc);
  };
  M.city = function (pcs, x, y, clan, taille, cap, S, R) {
    const roof = S.clan[clan].toit || S.clan[clan].c, wall = S.col.murClair;
    const spots = [[0.12, -0.12, 'y'], [-0.12, 0.12, 'x'], [0.16, 0.18, 'y'], [-0.2, -0.16, 'x'], [0.0, 0.0, 'y']];
    const n = Math.min(5, 1 + taille);
    for (let q = 0; q < n; q++) {
      const [a, b, axe] = spots[q]; const pc = new Piece(x + a + y + b);
      (S.house || M.house)(pc, x + a, y + b, q === 4 ? 1.25 : 1, wall, roof, S, axe);
      pcs.push(pc);
    }
    if (taille >= 3) { const pc = new Piece(x + y + 0.35); pc.cyl(x + 0.25, y - 0.25, 0, 0.38, 0.07, 8, wall, 'mur'); pc.cone(x + 0.25, y - 0.25, 0.38, 0.14, 0.1, 8, roof, 'toit'); pcs.push(pc); }
    // mât et drapeau
    const pc = new Piece(x + y - 0.3);
    pc.line([x - 0.3, y - 0.05, 0], [x - 0.3, y - 0.05, 0.5], S.col.bois, 0.012, 'bois');
    pc.flag(x - 0.3, y - 0.05, 0.5, 0.16, 0.11, S.clan[clan].c, 'clan');
    if (cap) pc.ball(x - 0.3, y - 0.05, 0.54, 0.035, S.col.or || '#f2c14e', 'or');
    pcs.push(pc);
  };
  M.unit = function (pcs, x, y, clan, type, S, R) {
    const C = S.clan[clan].c, D = S.clan[clan].d || mul(C, 0.7), pc = new Piece(x + y), k = S.unitScale || 1.35;
    const u = v => v * k;
    // anneau du clan
    pc.flat(circle(x, y, u(0.24), 24).map(p => [p[0], p[1], 0.004]), C, 'anneau');
    let z0 = 0, bx = x;
    if (type === 'cavalier') {
      const m = S.col.monture;
      pc.box(x + u(0.11), y - u(0.05), 0, u(0.05), u(0.05), u(0.1), m, 'monture'); pc.box(x + u(0.11), y + u(0.05), 0, u(0.05), u(0.05), u(0.1), m, 'monture');
      pc.box(x - u(0.1), y - u(0.05), 0, u(0.05), u(0.05), u(0.1), m, 'monture'); pc.box(x - u(0.1), y + u(0.05), 0, u(0.05), u(0.05), u(0.1), m, 'monture');
      pc.box(x, y, u(0.1), u(0.34), u(0.15), u(0.12), m, 'monture');
      pc.box(x - u(0.2), y, u(0.16), u(0.1), u(0.1), u(0.14), m, 'monture');
      pc.box(x - u(0.26), y, u(0.22), u(0.06), u(0.08), u(0.06), m, 'monture');
      z0 = u(0.22); bx = x + u(0.03);
      pc.frustum(bx, y, z0, z0 + u(0.18), u(0.1), u(0.08), 8, C, 'clan');
    } else {
      pc.frustum(x, y, 0, u(0.06), u(0.15), u(0.15), 10, D, 'clan');
      pc.frustum(x, y, u(0.06), u(0.26), u(0.15), u(0.1), 10, C, 'clan');
      pc.frustum(x, y, u(0.26), u(0.29), u(0.11), u(0.11), 10, D, 'clan');
    }
    const hz = type === 'cavalier' ? z0 + u(0.18) : u(0.29);
    pc.ball(bx, y, hz + u(0.075), u(0.085), S.col.peau, 'peau');
    (S.hat || M.hat)(pc, bx, y, hz + u(0.1), clan, S, u);
    const wy = y + u(0.17);
    if (type === 'lancier' || type === 'cavalier') { pc.line([bx - u(0.02), wy, z0], [bx - u(0.02), wy, z0 + u(0.58)], S.col.bois, u(0.016), 'bois'); pc.cone(bx - u(0.02), wy, z0 + u(0.58), u(0.1), u(0.035), 4, S.col.metal, 'metal'); }
    if (type === 'archer') { pc.line([bx - u(0.03), wy, u(0.06)], [bx - u(0.03), wy + u(0.04), u(0.26)], S.col.bois, u(0.02), 'bois'); pc.line([bx - u(0.03), wy + u(0.04), u(0.26)], [bx - u(0.03), wy, u(0.46)], S.col.bois, u(0.02), 'bois'); pc.line([bx - u(0.03), wy, u(0.06)], [bx - u(0.03), wy, u(0.46)], S.col.corde || '#f4f0e6', u(0.006), 'corde'); }
    if (type === 'pavois') { pc.prism([[x - u(0.2), y - u(0.13)], [x - u(0.17), y - u(0.13)], [x - u(0.17), y + u(0.13)], [x - u(0.2), y + u(0.13)]], u(0.02), u(0.34), D, 'clan'); pc.box(x - u(0.205), y, u(0.14), u(0.02), u(0.07), u(0.07), S.col.metal, 'metal'); }
    pcs.push(pc);
  };
  M.hat = function (pc, x, y, z, clan, S, u) {
    u = u || (v => v);
    const C = S.clan[clan].c, D = S.clan[clan].d || mul(C, 0.7);
    if (clan === 'crocs') { pc.frustum(x, y, z - u(0.01), z + u(0.05), u(0.09), u(0.07), 8, D, 'clan'); pc.cone(x + u(0.01), y - u(0.08), z + u(0.03), u(0.11), u(0.025), 4, S.col.corne, 'corne'); pc.cone(x + u(0.01), y + u(0.08), z + u(0.03), u(0.11), u(0.025), 4, S.col.corne, 'corne'); }
    if (clan === 'mur') { pc.box(x, y, z - u(0.02), u(0.19), u(0.19), u(0.07), D, 'clan'); pc.box(x, y, z + u(0.05), u(0.07), u(0.07), u(0.05), S.col.metal, 'metal'); }
    if (clan === 'veil') { pc.frustum(x, y, z - u(0.01), z + u(0.015), u(0.13), u(0.13), 10, D, 'clan'); pc.cone(x, y, z + u(0.015), u(0.22), u(0.08), 8, D, 'clan'); pc.ball(x, y, z + u(0.25), u(0.03), S.col.or || '#f2c14e', 'or'); }
    if (clan === 'vents') { pc.frustum(x, y, z - u(0.01), z + u(0.04), u(0.095), u(0.085), 8, D, 'clan'); pc.prism([[x + u(0.03), y - u(0.015)], [x + u(0.05), y - u(0.015)], [x + u(0.05), y + u(0.015)], [x + u(0.03), y + u(0.015)]], z, z + u(0.2), S.col.plume || '#ffffff', 'plume'); }
  };
  M.monster = function (pcs, x, y, S, R) {
    const pc = new Piece(x + y + 0.05), c = S.col.monstre, c2 = S.col.monstre2 || mix(c, '#ffffff', 0.25), e = S.col.oeil;
    pc.flat(circle(x, y, 0.34, 16).map(p => [p[0], p[1], 0.004]), S.col.monstreSol || mul(c, 0.5), 'ombre');
    // longues pattes
    [[0.16, -0.08], [0.16, 0.1], [-0.12, -0.1], [-0.12, 0.08]].forEach(([a, b]) => pc.line([x + a, y + b, 0], [x + a * 0.8, y + b * 0.8, 0.2], c, 0.045, 'monstre'));
    // queue de brume
    pc.ball(x + 0.36, y + 0.1, 0.32, 0.07, c2, 'brume'); pc.ball(x + 0.3, y + 0.06, 0.27, 0.09, c2, 'brume');
    pc.ball(x + 0.16, y + 0.02, 0.24, 0.14, c, 'monstre');
    pc.ball(x + 0.0, y + 0.0, 0.25, 0.15, c, 'monstre');
    pc.ball(x - 0.16, y - 0.02, 0.32, 0.12, c, 'monstre');
    pc.cone(x - 0.16, y - 0.1, 0.4, 0.13, 0.04, 4, c, 'monstre');
    pc.cone(x - 0.2, y + 0.02, 0.4, 0.13, 0.04, 4, c, 'monstre');
    pc.ball(x - 0.27, y - 0.06, 0.29, 0.07, c, 'monstre');
    pc.ball(x - 0.25, y - 0.1, 0.34, 0.03, e, 'oeil');
    pc.ball(x - 0.27, y - 0.01, 0.34, 0.03, e, 'oeil');
    pcs.push(pc);
  };
  M.antre = function (pcs, x, y, S, R) {
    const pc = new Piece(x + y + 0.2);
    pc.pyr(circle(x + 0.12, y + 0.08, 0.3, 6, 0.4), 0, [x + 0.12, y + 0.1, 0.42], S.col.roche2 || S.col.roche, 'roche');
    pc.pyr(circle(x - 0.12, y + 0.22, 0.17, 5, 1), 0, [x - 0.12, y + 0.22, 0.24], S.col.roche2 || S.col.roche, 'roche');
    pc.pyr(circle(x + 0.2, y - 0.22, 0.14, 5, 2), 0, [x + 0.2, y - 0.22, 0.2], S.col.roche2 || S.col.roche, 'roche');
    pcs.push(pc);
    const pm = new Piece(x + y - 0.1);
    pm.flat([[x - 0.16, y - 0.16, 0.0], [x - 0.16, y + 0.12, 0.0], [x - 0.15, y + 0.1, 0.16], [x - 0.14, y - 0.02, 0.24], [x - 0.15, y - 0.14, 0.15]], S.col.gouffre, 'gouffre');
    pm.ball(x - 0.16, y - 0.07, 0.1, 0.018, S.col.oeil, 'oeil'); pm.ball(x - 0.16, y + 0.03, 0.1, 0.018, S.col.oeil, 'oeil');
    pcs.push(pm);
  };
  M.cloud = function (pcs, x, y, S, R) {
    const pc = new Piece(x + y);
    [[0.12, 0.12, 0.17, 0.12], [-0.12, 0.1, 0.15, 0.1], [0.08, -0.14, 0.16, 0.11], [-0.1, -0.12, 0.15, 0.14], [0, 0, 0.2, 0.2]].forEach(([a, b, r, z]) => pc.ball(x + a, y + b, z, r, S.col.nuage, 'nuage'));
    pcs.push(pc);
  };

  // ---------- Construction de la scène ----------
  function build(scene, moment, S) {
    const R = rng(42);
    const terr = scene.terrain, D = scene[moment];
    const key = (i, j) => i + ',' + j;
    let visible;
    if (D.visibles) { visible = new Set(D.visibles); }
    else { visible = new Set(); const hid = new Set(D.cachees || []); for (let i = 0; i < 8; i++) for (let j = 0; j < 8; j++) if (!hid.has(key(i, j))) visible.add(key(i, j)); }
    const slabs = [], objs = [];
    const lieux = {}; (D.lieux || []).forEach(l => lieux[l.case] = l);
    const MM = Object.assign({}, M, S.models || {});
    for (let i = 7; i >= 0; i--) for (let j = 7; j >= 0; j--) {
      const t = terr[i][j], k = key(i, j), vis = visible.has(k);
      const x = i, y = j;
      const pc = new Piece(i + j); pc.isSlab = true; pc.tile = [i, j]; pc.t = t; pc.vis = vis;
      if (!vis) { MM.slab(pc, x, y, S, 'P', S.col.nuageSol || S.col.nuage); pc.fog = true; slabs.push(pc); MM.cloud(objs, x, y, S, R); continue; }
      const top = { P: S.col.plaine, F: S.col.foret, C: S.col.colline, M: S.col.montagne, E: S.col.eau }[t];
      MM.slab(pc, x, y, S, t, top); slabs.push(pc);
      const l = lieux[k];
      if (t === 'F' && !(l && (l.type === 'ville' || l.type === 'ruine'))) MM.forest(objs, x, y, S, R);
      if (t === 'F' && l && l.type === 'ruine') { const pc2 = new Piece(x + y + 0.4); (S.tree || M.tree)(pc2, x + 0.3, y + 0.28, 1, S, R); objs.push(pc2); const pc3 = new Piece(x + y + 0.1); (S.tree || M.tree)(pc3, x - 0.3, y + 0.32, 0.9, S, R); objs.push(pc3); }
      if (t === 'C' && !l) MM.hill(objs, x, y, S, R);
      if (t === 'M') MM.mountain(objs, x, y, S, R);
      if (t === 'E') MM.waves(objs, x, y, S, R);
      if (t === 'P' && !l) MM.tuft(objs, x, y, S, R);
    }
    (D.lieux || []).forEach(l => {
      const [i, j] = l.case.split(',').map(Number);
      if (!visible.has(l.case)) return;
      if (l.type === 'village') MM.village(objs, i, j, S, R);
      if (l.type === 'ruine') MM.ruine(objs, i, j, S, R);
      if (l.type === 'antre') MM.antre(objs, i, j, S, R);
      if (l.type === 'ville') MM.city(objs, i, j, l.clan, l.taille, l.capitale, S, R);
    });
    (D.unites || []).forEach(u => { const [i, j] = u.case.split(',').map(Number); MM.unit(objs, i + 0.08, j + 0.06, u.clan, u.type, S, R); });
    (D.monstres || []).forEach(m => { const [i, j] = m.case.split(',').map(Number); MM.monster(objs, i, j, S, R); });
    objs.sort((a, b) => b.depth - a.depth);
    return { slabs, objs, lieux, visible };
  }

  // ---------- Rendu SVG ----------
  function pathOf(cam, P) { return 'M' + P.map(p => cam.p(p[0], p[1], p[2]).map(v => v.toFixed(1)).join(',')).join('L') + 'Z'; }
  function renderPieces(cam, pieces, S, ctx) {
    let out = '';
    pieces.forEach(pc => {
      if (S.pieceStart) out += S.pieceStart(pc, cam, ctx) || '';
      else if (S.pieceAttr) out += '<g ' + S.pieceAttr(pc, ctx) + '>';
      pc.f.forEach(f => {
        if (f.ball) {
          const [cx, cy] = cam.p(f.x, f.y, f.z); const r = f.r * cam.zs * 0.95;
          out += S.ball(cx, cy, r, f, ctx, cam);
        } else if (f.line) {
          const A = cam.p(...f.A), B = cam.p(...f.B);
          out += S.line(A, B, f.w * cam.zs, f, ctx);
        } else {
          const d = pathOf(cam, f.P);
          out += S.face(d, f, lambert(f.n), role(f.n), ctx, cam);
        }
      });
      if (S.pieceEnd) out += S.pieceEnd(pc, cam, ctx) || '';
      else if (S.pieceAttr) out += '</g>';
    });
    return out;
  }

  // Plateau complet. opts : {w, h, hw, X0, Y0, moment}
  function board(scene, moment, S, o) {
    if (S.passes && !o.inPass) return S.passes.map(p => { S.mode = p.mode; const r = '<g ' + (p.attr || '') + '>' + board(scene, moment, S, Object.assign({}, o, { inPass: true })) + '</g>'; S.mode = null; return r; }).join('');
    const cam = new Camera(o.hw, o.X0, o.Y0);
    const sc = build(scene, moment, S);
    const ctx = { moment, night: moment === 'nuit', cam, S, R: rng(7) };
    let s = '';
    s += renderPieces(cam, sc.slabs, S, ctx);
    if (S.afterSlabs) s += S.afterSlabs(cam, sc, ctx, scene);
    s += renderPieces(cam, sc.objs, S, ctx);
    if (S.afterAll) s += S.afterAll(cam, sc, ctx, scene);
    return s;
  }

  // Une seule pièce de la planche, centrée dans un cadre (w × h).
  function piece(kind, arg, S, o) {
    if (S.passes && !o.inPass) return S.passes.map(p => { S.mode = p.mode; const r = '<g ' + (p.attr || '') + '>' + piece(kind, arg, S, Object.assign({}, o, { inPass: true })) + '</g>'; S.mode = null; return r; }).join('');
    const R = rng(11); const MM = Object.assign({}, M, S.models || {});
    const cam = new Camera(o.hw, o.X0, o.Y0);
    const slabs = [], objs = [];
    const pc = new Piece(0); pc.isSlab = true;
    const ctx = { moment: o.moment || 'jour', night: o.moment === 'nuit', cam, S, R: rng(3), planche: true };
    if (kind === 'terrain') {
      const t = arg, top = { P: S.col.plaine, F: S.col.foret, C: S.col.colline, M: S.col.montagne, E: S.col.eau }[t];
      MM.slab(pc, 0, 0, S, t, top); slabs.push(pc);
      if (t === 'F') MM.forest(objs, 0, 0, S, R); if (t === 'C') MM.hill(objs, 0, 0, S, R); if (t === 'M') MM.mountain(objs, 0, 0, S, R);
      if (t === 'E') MM.waves(objs, 0, 0, S, R); if (t === 'P') MM.tuft(objs, 0, 0, S, R);
    } else {
      MM.slab(pc, 0, 0, S, 'P', S.col.plaine); slabs.push(pc);
      if (kind === 'ville') MM.city(objs, 0, 0, arg.clan, arg.taille, arg.cap, S, R);
      if (kind === 'unite') { MM.unit(objs, 0, 0, arg.clan, arg.type, S, R); }
      if (kind === 'monstre') MM.monster(objs, 0, 0, S, R);
      if (kind === 'antre') MM.antre(objs, 0, 0, S, R);
      if (kind === 'nuage') { slabs.length = 0; const f = new Piece(0); f.isSlab = true; MM.slab(f, 0, 0, S, 'P', S.col.nuageSol || S.col.nuage); slabs.push(f); MM.cloud(objs, 0, 0, S, R); }
    }
    objs.sort((a, b) => b.depth - a.depth);
    let s = renderPieces(cam, slabs, S, ctx) + renderPieces(cam, objs, S, ctx);
    if (ctx.night && S.afterAll) s += S.afterAll(cam, { slabs, objs, lieux: {}, visible: new Set(['0,0']) }, ctx, null);
    return s;
  }

  global.ISO = { board, piece, mix, mul, hex2rgb, rgb2hex, lum, contraste, rng, circle, Piece, Camera, M, lambert, role };
})(typeof window !== 'undefined' ? window : globalThis);
