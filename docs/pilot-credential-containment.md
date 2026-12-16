# Pilot credential containment

The earlier audit found a tracked bot API-key value matching the application’s generated format. Treat it as exposed. Its validity is unknown, and removing it from the working tree does not deactivate database records or remove copies from Git history.

1. An authorized operator inventories the databases that could accept the old key. On a private operator system, match its SHA-256 digest against the stored key records to identify the affected account. Deactivate all of that account’s active API keys, including any keys issued through the former self-service endpoint. Check prior revocation records if the original key has already been removed. Keep both the raw value and digest out of shell arguments, logs, tickets, and PRs.
2. Record environments checked, operator, date, and counts only. Include a zero count where the inventory confirms no matching credential. Keep the pilot closed while the affected database inventory or revocation status is unresolved. Before exposing a restored database, disable or rotate credentials for any account created by the former default seeder and revoke its existing API keys.
3. Keep the runner stopped. When bot provisioning is separately authorized, provision a replacement outside public signup and inject it only as `CHATVERSE_API_KEY` at runtime. Use a separate Base64-encoded random secret of at least 32 bytes for `CHATVERSE_JWT_SECRET`. Rotating the JWT secret invalidates existing sessions.

For the learning exercise, verify revocation with a disposable PostgreSQL database and a synthetic key. The backend checks the active flag on every API-key request. Obtain a successful protected response, deactivate that key in the database, and confirm the same running backend rejects the next request.
