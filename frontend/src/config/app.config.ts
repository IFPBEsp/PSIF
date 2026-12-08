export const appConfig = {
  environment: process.env.APP_ENV,
  appUrl: process.env.NEXT_PUBLIC_APP_URL,
  apiInternalUrl: process.env.API_INTERNAL_URL,
} as const;

const DEV_APP_ENV = "dev";

export function isDevAppEnv(value: string | undefined): boolean {
  return value?.trim() === DEV_APP_ENV;
}

export function isDevEnvironment(): boolean {
  return isDevAppEnv(process.env.APP_ENV);
}

export function isPublicDevEnvironment(): boolean {
  return isDevAppEnv(process.env.NEXT_PUBLIC_APP_ENV);
}
