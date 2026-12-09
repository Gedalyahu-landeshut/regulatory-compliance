FROM node:20-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --legacy-peer-deps
COPY . .
ARG PUBLIC_URL
ENV NODE_ENV=production NEXT_TELEMETRY_DISABLED=1
ENV NEXT_PUBLIC_API_URL=$PUBLIC_URL NEXT_PUBLIC_KEYCLOAK_URL=$PUBLIC_URL
ENV AUTH_KEYCLOAK_ID=dev-client AUTH_KEYCLOAK_SECRET=build-placeholder AUTH_KEYCLOAK_ISSUER=https://example.invalid/auth/realms/dev-realm AUTH_SECRET=build-placeholder-secret-not-used-at-runtime
RUN npm run build

FROM node:20-alpine
WORKDIR /app
ENV NODE_ENV=production NEXT_TELEMETRY_DISABLED=1 PORT=3000 HOSTNAME=0.0.0.0
COPY --from=build --chown=node:node /app/public ./public
COPY --from=build --chown=node:node /app/.next/standalone ./
COPY --from=build --chown=node:node /app/.next/static ./.next/static
USER node
EXPOSE 3000
CMD ["node", "server.js"]
