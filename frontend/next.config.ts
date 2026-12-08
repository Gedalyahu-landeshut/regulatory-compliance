import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // Turbopack root directory configuration
  turbopack: {
    root: __dirname,
  },

  // Disable static optimization to avoid global-error prerender bug in Next.js 16
  // This forces all pages to be server-rendered
  experimental: {
    // Disable static generation
    ppr: false,
  },

  // Enable standalone output for Docker optimization
  // This creates a minimal server.js and required dependencies
  output: "standalone",

  // Environment variables
  env: {
    NEXT_PUBLIC_API_URL: process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080",
    NEXT_PUBLIC_KEYCLOAK_URL: process.env.NEXT_PUBLIC_KEYCLOAK_URL || "http://localhost:8082",
    NEXT_PUBLIC_KEYCLOAK_REALM: process.env.NEXT_PUBLIC_KEYCLOAK_REALM || "dev-realm",
    NEXT_PUBLIC_KEYCLOAK_CLIENT_ID: process.env.NEXT_PUBLIC_KEYCLOAK_CLIENT_ID || "dev-client",
  },

  // API proxying is now handled by src/app/api/v1/[...path]/route.ts
  // This gives us full control over header forwarding and error handling
};

export default nextConfig;
