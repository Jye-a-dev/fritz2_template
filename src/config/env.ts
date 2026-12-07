import 'dotenv/config';
import { z } from 'zod';

const envSchema = z.object({
  PORT: z.coerce
    .number()
    .int()
    .min(1, 'PORT must be >= 1')
    .max(65535, 'PORT must be <= 65535')
    .default(5000),
  VITE_APP_URL: z.url('VITE_APP_URL must be a valid URL').default('http://localhost:5000'),
  VITE_API_BASE_URL: z
    .url('VITE_API_BASE_URL must be a valid URL')
    .default('http://localhost:8000/api'),
});

export type AppEnv = z.infer<typeof envSchema>;

export function parseAppEnv(source: Record<string, string | undefined> = process.env): AppEnv {
  const result = envSchema.safeParse(source);
  if (!result.success) {
    const details = result.error.issues
      .map((issue) => `  - ${issue.path.join('.') || 'env'}: ${issue.message}`)
      .join('\n');
    throw new Error(`Invalid environment configuration:\n${details}`);
  }
  return result.data;
}

export const env: AppEnv = parseAppEnv();
