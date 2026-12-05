# Help Desk Debug Lab — Java 17 & PostgreSQL

A console-based ticket management application focused on defect diagnosis, SQL correctness, transactional consistency, and incremental feature development. This version fixes the defects in the supplied educational starter project and adds SLA deadlines and pagination.

## Features

- Ticket listing, lookup, status filtering, and case-insensitive partial title search.
- Support-agent assignment and role validation.
- Ticket-specific comments and validated state transitions.
- Atomic status updates and history writes using JDBC transactions.
- Database-level email uniqueness and priority validation.
- SLA deadlines: CRITICAL 1h, HIGH 4h, MEDIUM 8h, LOW 24h.
- Overdue-ticket filtering backed by a partial index; resolved and closed tickets are excluded.
- Stable pagination with `LIMIT`, `OFFSET`, and `ORDER BY id`.

## Architecture

```mermaid
flowchart TD
    A[Console Main] --> B[TicketService]
    B --> C[TicketRepository interface]
    B --> D[UserRepository and CommentRepository]
    C --> E[JdbcTicketRepository]
    D --> F[JDBC implementations]
    E --> G[(PostgreSQL)]
    F --> G
```

The service owns business rules and deadline calculation. Repositories own parameterized SQL, row mapping, and transactions. Domain models represent tickets, users and comments.

## Getting started

Requirements: Java 17+, Maven, Docker with Compose (or a separate PostgreSQL database).

```bash
cp .env.example .env
# Edit .env and replace the example password with a local password.
set -a
source ./.env
set +a
docker compose up -d db
docker compose ps
mvn clean compile
mvn exec:java
```

The isolated database uses host port 5433 so an existing PostgreSQL service on port 5432 can continue running. Configuration uses `DB_URL`, `DB_USER`, and `DB_PASSWORD`. Never commit `.env`.

## Verification

Run the following only on the dedicated disposable lab database: the original diagnostic resets tables and sample data before each check.

```bash
mvn -q exec:java -Dexec.mainClass=edu.helpdesk.Diagnostics
mvn -q exec:java -Dexec.mainClass=edu.helpdesk.SlaDiagnostics
```

The unchanged original suite targets **11 PASS / 0 FAIL**. The additional suite targets **5 PASS / 0 FAIL**, covering four SLA priorities, overdue filtering, exclusion of future and completed tickets, pagination, and rollback/lifecycle. The Java sources were compiled with `javac --release 17`; database-backed results must be verified locally.

The original diagnostic inserts sample records directly without a deadline. To restore SLA deadlines on those fixtures after the suite:

```bash
docker compose exec -T db psql -U "$DB_USER" -d "$DB_NAME" -v ON_ERROR_STOP=1 < db/maintenance/backfill_due_at.sql
```

See [RUN_RU.md](RUN_RU.md) for the complete reproducible baseline/fixed workflow and manual checks. The supplied assignment is retained in `STUDENT_TASK.md`.

## Scope

This is a learning project, not a production service. The console uses seeded users without authentication, the database is local, and tests require PostgreSQL. No external notification service or ML model is implemented.

Optional local model check (no database required):

```bash
mvn -q test-compile exec:java -Dexec.mainClass=edu.helpdesk.ModelChecks -Dexec.classpathScope=test
```

All 16 transition combinations passed in the local Java-only verification.
