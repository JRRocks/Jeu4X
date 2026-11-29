// Rendu des vues d'un style : node rendu.js DB-002 [jour,nuit,planche] [dossier de sortie] [dossier des rendus Blender]
// Sortie : <sortie>/<style>/<vue>.png, 1080 × 2400.
const { chromium } = require('playwright');
const path = require('path');
const fs = require('fs');
(async () => {
  const id = process.argv[2];
  const vues = (process.argv[3] || 'jour,nuit,planche').split(',');
  const sortie = process.argv[4] || path.join(__dirname, '..');
  const b3d = process.argv[5];
  const scene = JSON.parse(fs.readFileSync(path.join(__dirname, 'scene.json'), 'utf8'));
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 1080, height: 2400 }, deviceScaleFactor: 1 });
  page.on('console', m => { if (m.type() === 'error') console.log('console:', m.text()); });
  page.on('pageerror', e => console.log('erreur :', e.message));
  for (const vue of vues) {
    await page.goto('file://' + path.join(__dirname, 'page.html'));
    let assets = {};
    if (b3d) {
      const dir = path.join(b3d, id);
      if (vue !== 'planche') assets = { board: 'file://' + path.join(dir, 'plateau_' + vue + '.png'), boardTop: 420 };
      else { assets = { pieces: [] }; for (let q = 0; q < 30; q++) { const f = path.join(dir, 'piece_' + q + '.png'); assets.pieces.push(fs.existsSync(f) ? 'file://' + f : null); } }
    }
    await page.evaluate(([id, vue, scene, assets]) => window.dessiner(id, vue, scene, assets), [id, vue, scene, assets]);
    fs.mkdirSync(path.join(sortie, id), { recursive: true });
    await page.screenshot({ path: path.join(sortie, id, vue + '.png') });
    console.log(id, vue, 'ok');
  }
  await browser.close();
})();
