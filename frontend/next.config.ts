import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  output: "standalone",
  env: { NEXT_PUBLIC_APP_ENV: process.env.APP_ENV ?? "" },
};

export default nextConfig;
