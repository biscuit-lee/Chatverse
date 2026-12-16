# Upgrading Chatverse from M1

On an empty PostgreSQL 17 database, start the backend normally. Flyway applies V1–V3 and validates migration checksums on subsequent starts. Hibernate validates mapped columns. The optional M1 search script is now part of V2.

## Adopt an existing M1 database once

Schedule downtime for the generated column rewrite, GIN build and count repair. Stop the backend and all other writers. Run from the repository root with PostgreSQL 17 client tools. Set PGHOST, PGPORT, PGUSER and PGDATABASE for the source, use a protected password file, and set BACKUP_DIR to a private, empty directory outside the checkout. Use a disposable PostgreSQL cluster for the restore, with RESTORE_HOST and RESTORE_PORT pointing to it. Stop on any error.

```bash
umask 077
psql -X -c '\conninfo'
pg_dump -Fc -f "$BACKUP_DIR/m1.dump"
pg_dump --schema-only --no-owner --no-acl -f "$BACKUP_DIR/m1-schema.sql"
createdb -h "$RESTORE_HOST" -p "$RESTORE_PORT" chatverse_restore
pg_restore --exit-on-error --no-owner --no-acl -h "$RESTORE_HOST" -p "$RESTORE_PORT" -d chatverse_restore "$BACKUP_DIR/m1.dump"
psql -X -h "$RESTORE_HOST" -p "$RESTORE_PORT" -d chatverse_restore -c '\dt'
```

Compare the schema dump against the [captured M1 DDL](../backend/chatverse/src/test/resources/m1.sql) using the table and constraint definitions. Check all nine tables, identity columns, nullability, types, foreign keys, username and four reaction uniqueness constraints. Constraint names can differ. The only supported search additions are the stored English vector derived from post.content and its post_search_indx GIN index. V2 replaces those objects. Stop on other differences, especially any user-managed data in search_vector. If flyway_schema_history exists, inspect its history before proceeding.

Rehearse on the restored copy first. Use Flyway CLI 12.4.0 with FLYWAY_URL pointing to the verified JDBC database and FLYWAY_USER and FLYWAY_PASSWORD injected privately. Check the target against the intended host, port and database before each run. Baseline records V1 as already present without checking its contents.

```bash
flyway -schemas=public -baselineVersion=1 baseline
flyway -schemas=public -locations=filesystem:backend/chatverse/src/main/resources/db/migration migrate
```

After a successful rehearsal repeat on the verified source. Check the results with psql connected to the same target. Expect successful entries for versions 1–3, a valid GIN index and zero mismatches.

```sql
SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;
SELECT indisvalid, pg_get_indexdef(indexrelid) FROM pg_index
WHERE indexrelid = 'post_search_indx'::regclass;
SELECT p.id, p.comments_count, count(c.id) AS actual
FROM post p LEFT JOIN comment c ON c.post_id = p.id
GROUP BY p.id HAVING p.comments_count <> count(c.id);
```

Start the M2 backend and confirm schema validation and post search before admitting writes.

## Recovery

Keep the restored database private. A backup can reactivate revoked keys and restore seeded accounts. Before exposing any restored application, repeat the [credential containment checks](pilot-credential-containment.md), verify revocations, disable or rotate former seeded credentials and revoke those accounts' API keys. Keep the pilot closed until the inventory and revocation status are resolved.

Keep writers stopped on failure. PostgreSQL rolls back the failed migration. Earlier successful versions and the baseline persist. Inspect the history and resolve the cause before retrying migrate. Use a new migration to correct any version already applied. For recovery from backup, restore to a fresh database as above, verify the rows and point the M1 application at that database. M1 can reintroduce count drift. Account for any writes accepted since the backup before switching databases. Keep the original volume and backup until recovery is verified.
