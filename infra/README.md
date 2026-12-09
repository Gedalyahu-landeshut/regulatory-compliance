# Local use

With Docker Desktop running, start the local stack from the repository root:

```sh
docker compose -p reglocal -f infra/docker-compose.local.yml up --build -d
```

Open http://localhost:3000 and sign in with `admin` / `admin`. The Keycloak administration console is at http://keycloak.localhost:8082/auth/admin/ and its separate administrator also starts as `admin` / `admin`. To stop the stack without deleting its database:

```sh
docker compose -p reglocal -f infra/docker-compose.local.yml down
```

The local stack uses its own persistent database volume, HTTP, and development credentials. The frontend runs in development mode. Browsers normally resolve `keycloak.localhost` to 127.0.0.1; if necessary, add that mapping to your hosts file.
# Deployment

The stack runs the frontend, backend, Keycloak and PostgreSQL behind Caddy, which obtains and renews an HTTPS certificate. PostgreSQL and the application services are not exposed directly to the network.

1. Point a public DNS name at the server and allow inbound TCP ports 80 and 443 (and UDP 443 for HTTP/3).
2. Copy `infra/.env.example` to `infra/.env`. Set `DOMAIN`, `ACME_EMAIL`, and unique random values for the three secrets. For example, generate each secret with `openssl rand -hex 32`.
3. From the repository root, run:

   ```sh
   docker compose --env-file infra/.env -f infra/docker-compose.yml up --build -d
   ```

4. Open `https://YOUR_DOMAIN` and sign in with `admin` / `admin`. The Keycloak administration console is at `https://YOUR_DOMAIN/auth/admin/` and has a separate initial administrator with the same credentials. Change both passwords immediately. Create and manage additional application users in the `dev-realm` realm and assign the relevant realm roles.

Only one application user is imported. Both initial administrators are created on first initialization; restarting the stack does not reset passwords or users. Realm import runs only when the realm does not already exist. Changes to the realm JSON or client secret do not automatically update an existing realm: manage existing settings through Keycloak and keep the frontend client secret in sync.

The `postgres_data` volume holds both the application database and Keycloak database. Back up both databases regularly and test restoration; preserve `caddy_data` as well. `docker compose --env-file infra/.env -f infra/docker-compose.yml down` stops the services without deleting volumes. Removing the PostgreSQL volume permanently deletes the databases. Keep `infra/.env` private and persist it securely for disaster recovery.

A publicly reachable installation starts with well-known administrator passwords. Restrict access during initial setup until both passwords have been changed. This stack assumes one company per installation; user and realm administration remains with that company.

