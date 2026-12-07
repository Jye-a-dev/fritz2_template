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

console.log('[format] Running Prettier...');
const prettierStatus = runNpx(['prettier', '--write', '.']);
if (prettierStatus !== 0) process.exit(prettierStatus);

console.log('[format] Running ktlintFormat via Gradle...');
const ktlintStatus = runGradleSync(['ktlintFormat']);
process.exit(ktlintStatus);
