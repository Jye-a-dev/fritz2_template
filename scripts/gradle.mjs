import { spawn, spawnSync } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT_DIR = path.resolve(__dirname, '..');
const MIN_JAVA_MAJOR = 21;

function getJavaMajorVersion(javaHome) {
  if (!javaHome) return 0;
  const exe = process.platform === 'win32' ? 'java.exe' : 'java';
  const javaBin = path.join(javaHome, 'bin', exe);
  if (!fs.existsSync(javaBin)) return 0;

  const probe = spawnSync(javaBin, ['-version'], { encoding: 'utf8' });
  const output = `${probe.stdout ?? ''}\n${probe.stderr ?? ''}`;
  const match = output.match(/version\s+"(\d+)(?:\.(\d+))?/);
  if (!match) return 0;

  const major = Number(match[1]);
  // Legacy JDK 8 reports "1.8.x"
  return major === 1 ? Number(match[2] ?? 0) : major;
}

function collectCandidateJdkDirs() {
  const candidates = [];
  if (process.env.JAVA_HOME) {
    candidates.push(process.env.JAVA_HOME);
  }

  const scanSubdirs = (baseDir) => {
    if (!baseDir || !fs.existsSync(baseDir)) return;
    try {
      for (const entry of fs.readdirSync(baseDir, { withFileTypes: true })) {
        if (!entry.isDirectory()) continue;
        const full = path.join(baseDir, entry.name);
        candidates.push(full);
        const macHome = path.join(full, 'Contents', 'Home');
        if (fs.existsSync(macHome)) candidates.push(macHome);
      }
    } catch {
      // Ignore unreadable system directories
    }
  };

  scanSubdirs(path.join(os.homedir(), '.jdks'));

  if (process.platform === 'win32') {
    scanSubdirs('C:\\Program Files\\Java');
    scanSubdirs('C:\\Program Files\\Eclipse Adoptium');
    scanSubdirs('C:\\Program Files\\Microsoft');
    scanSubdirs('C:\\Program Files\\Zulu');
  } else if (process.platform === 'darwin') {
    scanSubdirs('/Library/Java/JavaVirtualMachines');
    scanSubdirs(path.join(os.homedir(), 'Library/Java/JavaVirtualMachines'));
    candidates.push('/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home');
  } else {
    scanSubdirs('/usr/lib/jvm');
  }

  return [...new Set(candidates)];
}

export function resolveJavaHome() {
  const candidates = collectCandidateJdkDirs();
  let best = null;
  let bestVersion = 0;

  for (const candidate of candidates) {
    const version = getJavaMajorVersion(candidate);
    if (version >= MIN_JAVA_MAJOR) {
      if (version === 21) return { javaHome: candidate, version };
      if (version > bestVersion) {
        best = candidate;
        bestVersion = version;
      }
    }
  }

  return best ? { javaHome: best, version: bestVersion } : null;
}

export function buildGradleEnv(extraEnv = {}) {
  const resolved = resolveJavaHome();
  if (!resolved) {
    throw new Error(
      `JDK ${MIN_JAVA_MAJOR}+ is required to run Gradle, but none was found. Set JAVA_HOME to JDK 21+.`,
    );
  }

  const binDir = path.join(resolved.javaHome, 'bin');
  const currentPath = process.env.PATH ?? process.env.Path ?? '';
  const updatedPath = `${binDir}${path.delimiter}${currentPath}`;
  const env = {
    ...process.env,
    ...extraEnv,
    JAVA_HOME: resolved.javaHome,
    PATH: updatedPath,
  };
  if (process.platform === 'win32') {
    env.Path = updatedPath;
  }
  return env;
}

export function spawnGradle(args, extraEnv = {}) {
  const env = buildGradleEnv(extraEnv);
  if (process.platform === 'win32') {
    const wrapperBat = path.join(ROOT_DIR, 'gradlew.bat');
    return spawn('cmd.exe', ['/c', wrapperBat, ...args], {
      cwd: ROOT_DIR,
      env,
      stdio: 'inherit',
    });
  }

  const wrapperSh = path.join(ROOT_DIR, 'gradlew');
  return spawn(wrapperSh, args, {
    cwd: ROOT_DIR,
    env,
    stdio: 'inherit',
  });
}

export function runGradleSync(args, extraEnv = {}) {
  const env = buildGradleEnv(extraEnv);
  const res =
    process.platform === 'win32'
      ? spawnSync('cmd.exe', ['/c', path.join(ROOT_DIR, 'gradlew.bat'), ...args], {
          cwd: ROOT_DIR,
          env,
          stdio: 'inherit',
        })
      : spawnSync(path.join(ROOT_DIR, 'gradlew'), args, {
          cwd: ROOT_DIR,
          env,
          stdio: 'inherit',
        });

  if (res.error) throw res.error;
  return res.status ?? 1;
}

const isMain = process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url);
if (isMain) {
  const args = process.argv.slice(2);
  if (args.length === 0) {
    console.error('Usage: node scripts/gradle.mjs <gradle-args...>');
    process.exit(1);
  }
  const code = runGradleSync(args);
  process.exit(code);
}
