// Pose l'interface de chaque style sur ses rendus : jour.png et nuit.png (1080 × 2400), planche.png.
// Usage : node compose.js <dossier node_modules/@fontsource> <dossier des rendus> [style]
const fs = require('fs'), path = require('path');
const { chromium } = require('playwright');
const [src, rendus, seul] = process.argv.slice(2);
const ici = __dirname, sortie = path.join(ici, '..');
const NUM = { miniature: 34, argile: 35, cubes: 36, lavis: 37, gouache: 38, jouet: 39, papier: 40, ligne: 41, pixel: 42, gravure: 43 };
fs.mkdirSync(path.join(ici, 'fonts'), { recursive: true });
for (const fam of fs.readdirSync(src)) {
  const d = path.join(src, fam, 'files');
  if (!fs.existsSync(d)) continue;
  for (const f of fs.readdirSync(d)) if (/-latin-\d+-normal\.woff2$/.test(f)) fs.copyFileSync(path.join(d, f), path.join(ici, 'fonts', f));
}
(async () => {
  const b = await chromium.launch();
  const p = await b.newPage({ deviceScaleFactor: 3, viewport: { width: 360, height: 800 } });
  p.on('pageerror', e => console.log('ERREUR', e.message));
  for (const [id, n] of Object.entries(NUM)) {
    if (seul && seul !== id) continue;
    const dos = path.join(sortie, `DA-0${n}`);
    fs.mkdirSync(dos, { recursive: true });
    for (const m of ['jour', 'nuit']) {
      await p.setViewportSize({ width: 360, height: 800 });
      await p.goto(`file://${ici}/ecran.html?style=${id}&moment=${m}&rendus=${encodeURIComponent('file://' + rendus)}`);
      await p.waitForSelector('body[data-pret="1"]');
      await p.locator('#ecran').screenshot({ path: path.join(dos, m + '.png') });
    }
    await p.setViewportSize({ width: 1660, height: 1200 });
    const q = await b.newPage({ deviceScaleFactor: 1, viewport: { width: 1660, height: 1200 } });
    await q.goto(`file://${ici}/ecran.html?style=${id}&vue=planche&rendus=${encodeURIComponent('file://' + rendus)}`);
    await q.waitForSelector('body[data-pret="1"]');
    await q.locator('#planche').screenshot({ path: path.join(dos, 'planche.png') });
    await q.close();
    console.log('ok', id);
  }
  await b.close();
})();
