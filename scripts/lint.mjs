import { spawnSync } from 'node:child_process';
import { ROOT_DIR } from './env.mjs';
import { runGradleSync } from './gradle.mjs';

function runNpx(args) {
  const res =
    process.platform === 'win32'
      ? spawnSync('cmd.exe', ['/c', 'npx.cmd', ...args], { cwd: ROOT_DIR, stdio: 'inherit' })
      : spawnSync('npx', args, { cwd: ROOT_DIR, stdio: 'inherit' });
  return res.status ?? 1;
}

console.log('[lint] Running ESLint...');
const eslintStatus = runNpx(['eslint', '.']);
if (eslintStatus !== 0) process.exit(eslintStatus);

console.log('[lint] Running ktlintCheck via Gradle...');
const ktlintStatus = runGradleSync(['ktlintCheck']);
process.exit(ktlintStatus);
