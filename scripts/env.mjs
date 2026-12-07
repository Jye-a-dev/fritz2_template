import dotenv from 'dotenv';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { z } from 'zod';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
export const ROOT_DIR = path.resolve(__dirname, '..');

const envSchema = z.object({
  PORT: z.coerce.number().int().min(1).max(65535).default(5000),
  VITE_APP_URL: z.url().default('http://localhost:5000'),
  VITE_API_BASE_URL: z.url().default('http://localhost:8000/api'),
});

export function loadValidatedEnv() {
  const envPath = path.join(ROOT_DIR, '.env');
  const fileEnv = fs.existsSync(envPath) ? dotenv.parse(fs.readFileSync(envPath)) : {};

  const merged = {
    PORT: process.env.PORT ?? fileEnv.PORT ?? '5000',
    VITE_APP_URL: process.env.VITE_APP_URL ?? fileEnv.VITE_APP_URL ?? 'http://localhost:5000',
    VITE_API_BASE_URL:
      process.env.VITE_API_BASE_URL ?? fileEnv.VITE_API_BASE_URL ?? 'http://localhost:8000/api',
  };

  const parsed = envSchema.safeParse(merged);
  if (!parsed.success) {
    const details = parsed.error.issues
      .map((issue) => `  - ${issue.path.join('.') || 'env'}: ${issue.message}`)
      .join('\n');
    console.error(`[env] Invalid environment configuration:\n${details}`);
    process.exit(1);
  }

  return {
    ...parsed.data,
    host: '0.0.0.0',
  };
}
