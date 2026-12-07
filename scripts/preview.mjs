import fs from 'node:fs';
import http from 'node:http';
import path from 'node:path';
import { loadValidatedEnv, ROOT_DIR } from './env.mjs';

const { PORT, host } = loadValidatedEnv();
const distDir = path.join(ROOT_DIR, 'dist');
const indexHtml = path.join(distDir, 'index.html');

if (!fs.existsSync(indexHtml)) {
  console.error('[preview] Missing dist/index.html. Run `npm run build` first.');
  process.exit(1);
}

const MIME_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.mjs': 'application/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.ico': 'image/x-icon',
  '.map': 'application/json; charset=utf-8',
  '.wasm': 'application/wasm',
};

const server = http.createServer((req, res) => {
  const reqPath = (req.url ?? '/').split('?')[0] ?? '/';
  const safePath = path.normalize(reqPath).replace(/^(\.\.[/\\])+/, '');
  let filePath = path.join(
    distDir,
    safePath === '/' || safePath === '\\' ? 'index.html' : safePath,
  );

  if (!fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
    filePath = indexHtml;
  }

  const ext = path.extname(filePath).toLowerCase();
  res.writeHead(200, { 'Content-Type': MIME_TYPES[ext] ?? 'application/octet-stream' });
  fs.createReadStream(filePath).pipe(res);
});

server.listen(PORT, host, () => {
  console.log(`[preview] Serving dist/ at http://${host}:${PORT} (http://localhost:${PORT})`);
});
