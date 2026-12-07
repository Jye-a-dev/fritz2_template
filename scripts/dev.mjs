import { spawn, spawnSync } from 'node:child_process';
import path from 'node:path';
import { loadValidatedEnv, ROOT_DIR } from './env.mjs';
import { spawnGradle } from './gradle.mjs';

const { PORT, VITE_APP_URL, VITE_API_BASE_URL, host } = loadValidatedEnv();
const cssInput = path.join(ROOT_DIR, 'src/jsMain/css/input.css');
const cssOutput = path.join(ROOT_DIR, 'src/jsMain/resources/styles.css');

function runTailwindOnce() {
  const args = ['@tailwindcss/cli', '-i', cssInput, '-o', cssOutput];
  const res =
    process.platform === 'win32'
      ? spawnSync('cmd.exe', ['/c', 'npx.cmd', ...args], { cwd: ROOT_DIR, stdio: 'inherit' })
      : spawnSync('npx', args, { cwd: ROOT_DIR, stdio: 'inherit' });

  if (res.status !== 0) {
    process.exit(res.status ?? 1);
  }
}

runTailwindOnce();

const tailwindWatchArgs = ['@tailwindcss/cli', '-i', cssInput, '-o', cssOutput, '--watch'];
const tailwindChild =
  process.platform === 'win32'
    ? spawn('cmd.exe', ['/c', 'npx.cmd', ...tailwindWatchArgs], {
        cwd: ROOT_DIR,
        stdio: 'inherit',
      })
    : spawn('npx', tailwindWatchArgs, {
        cwd: ROOT_DIR,
        stdio: 'inherit',
      });

const appUrl =
  process.env.PORT && !process.env.VITE_APP_URL ? `http://localhost:${PORT}` : VITE_APP_URL;

console.log(
  `[dev] Starting Fritz2 dev server on http://${host}:${PORT} (http://localhost:${PORT})`,
);

const gradleChild = spawnGradle(['jsBrowserDevelopmentRun', '--continuous'], {
  PORT: String(PORT),
  VITE_APP_URL: appUrl,
  VITE_API_BASE_URL,
});

function shutdown(signal) {
  if (!tailwindChild.killed) tailwindChild.kill(signal);
  if (!gradleChild.killed) gradleChild.kill(signal);
}

process.on('SIGINT', () => {
  shutdown('SIGINT');
  process.exit(0);
});

process.on('SIGTERM', () => {
  shutdown('SIGTERM');
  process.exit(0);
});

gradleChild.on('exit', (code) => {
  if (!tailwindChild.killed) tailwindChild.kill();
  process.exit(code ?? 0);
});
