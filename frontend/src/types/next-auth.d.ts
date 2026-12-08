/**
 * Type augmentation for NextAuth.js
 *
 * Extends the default NextAuth types to include custom properties
 * for roles, tokens, and user metadata.
 */

import { DefaultSession, DefaultUser } from "next-auth"
import { JWT as DefaultJWT } from "next-auth/jwt"

declare module "next-auth" {
  /**
   * Extended session interface with Keycloak-specific data
   */
  interface Session {
    user: {
      id: string
      email: string
      name?: string | null
      image?: string | null
      roles: string[]
      preferredUsername?: string
    } & DefaultSession["user"]
    accessToken: string
    accessTokenExpires: number
    refreshToken: string
    error?: "RefreshAccessTokenError"
  }

  /**
   * Extended user interface from Keycloak
   */
  interface User extends DefaultUser {
    id: string
    email: string
    name?: string | null
    image?: string | null
    roles?: string[]
    preferredUsername?: string
  }
}

declare module "next-auth/jwt" {
  /**
   * Extended JWT interface with token management
   */
  interface JWT extends DefaultJWT {
    accessToken: string
    accessTokenExpires: number
    refreshToken: string
    refreshTokenExpires?: number
    user: {
      id: string
      email: string
      name?: string | null
      image?: string | null
      roles: string[]
      preferredUsername?: string
    }
    error?: "RefreshAccessTokenError"
  }
}
