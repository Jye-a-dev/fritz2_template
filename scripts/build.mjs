import { spawnSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { loadValidatedEnv, ROOT_DIR } from './env.mjs';
import { runGradleSync } from './gradle.mjs';

const { PORT, VITE_APP_URL, VITE_API_BASE_URL } = loadValidatedEnv();
const cssInput = path.join(ROOT_DIR, 'src/jsMain/css/input.css');
const cssOutput = path.join(ROOT_DIR, 'src/jsMain/resources/styles.css');

console.log('[build] Compiling Tailwind CSS v4...');
const twArgs = ['@tailwindcss/cli', '-i', cssInput, '-o', cssOutput, '--minify'];
const twRes =
  process.platform === 'win32'
    ? spawnSync('cmd.exe', ['/c', 'npx.cmd', ...twArgs], { cwd: ROOT_DIR, stdio: 'inherit' })
    : spawnSync('npx', twArgs, { cwd: ROOT_DIR, stdio: 'inherit' });

if (twRes.status !== 0) {
  process.exit(twRes.status ?? 1);
}

console.log('[build] Building Fritz2 Kotlin/JS production distribution...');
const gradleStatus = runGradleSync(['jsBrowserDistribution'], {
  PORT: String(PORT),
  VITE_APP_URL,
  VITE_API_BASE_URL,
});

if (gradleStatus !== 0) {
  process.exit(gradleStatus);
}

const webpackDistDir = path.join(ROOT_DIR, 'build/dist/js/productionExecutable');
const targetDistDir = path.join(ROOT_DIR, 'dist');

if (!fs.existsSync(webpackDistDir)) {
  console.error(`[build] Expected production output not found at ${webpackDistDir}`);
  process.exit(1);
}

fs.rmSync(targetDistDir, { recursive: true, force: true });
fs.cpSync(webpackDistDir, targetDistDir, { recursive: true });
console.log(`[build] Production bundle ready in ${targetDistDir}`);
