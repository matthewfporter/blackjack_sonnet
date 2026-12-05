---
name: postgres-blackjack-db
description: Safe procedures for the local blackjack_sonnet PostgreSQL database. Use when inspecting data or schema, running psql, changing a JPA entity's mapping, writing SQL, or diagnosing database errors.
---

# blackjack_sonnet database

Local development only: `localhost:5432`, database `blackjack_sonnet`, user `blackjack_admin`, password `postgres`.

## Inspect (read-only)
```bash
PGPASSWORD=postgres PGOPTIONS='-c default_transaction_read_only=on' \
  psql -h localhost -p 5432 -U blackjack_admin -d blackjack_sonnet -v ON_ERROR_STOP=1 -c '\d game_record'
```

## Facts
- `game_record` is mapped by `backend/src/main/java/com/example/blackjack/history/GameRecord.java`.
- `ddl-auto: update` manages the schema; there is no migration tool.
- The newest row's (highest `id`) `running_balance` is the current balance.
- Hands are comma-separated card codes, such as `AS,10H`.

## Checklist: before any change to data or schema
- [ ] The user approved this specific change. If not, return the SQL, its effect and a rollback plan, and stop.
- [ ] The target is the local database above.
- [ ] Back up first with `pg_dump` (same connection flags) to a file outside the repository.
- [ ] Run in one transaction, without the read-only option.
- [ ] Verify the result, including the latest `running_balance`.

## Checklist: entity mapping changes
- [ ] Compare the entity with the live schema.
- [ ] Renamed or dropped columns, type changes and new `NOT NULL` columns on existing rows need manual SQL.
- [ ] A new `Outcome` value: check the `outcome` check constraint and the column length of 16.
- [ ] Save scripts under `backend/db/`.
- [ ] `./mvnw test` passes (it uses this database, and startup can alter the schema).
