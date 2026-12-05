# Help Desk — PostgreSQL & JDBC

A database-backed evolution of the Java 17 Help Desk project. The application persists users, support tickets, categories, departments, comments, and status history in PostgreSQL instead of an in-memory collection.

## Features

- JDBC repositories for ticket and user CRUD with parameterized SQL and generated IDs.
- Transactional ticket assignment and status changes, including status history and rollback.
- Row-level locking (`SELECT ... FOR UPDATE`) to serialize concurrent status changes.
- User roles, active categories, external and internal comments, and input validation.
- Combined status/priority filtering, case-insensitive search (`ILIKE`), and JOIN-based ticket details.
- SQL reporting by status, category, and support-agent workload.
- Existing console/email/Telegram notification interfaces; email and Telegram are simulated.

## Architecture

```mermaid
flowchart LR
    Main --> TicketService
    TicketService --> TicketRepository
    TicketService --> UserRepository
    TicketService --> CatalogRepository
    TicketService --> CommentRepository
    TicketService --> NotificationService
    TicketRepository --> JdbcTicketRepository
    UserRepository --> JdbcUserRepository
    CatalogRepository --> JdbcCatalogRepository
    CommentRepository --> JdbcCommentRepository
    JdbcTicketRepository --> PostgreSQL
    JdbcUserRepository --> PostgreSQL
    JdbcCatalogRepository --> PostgreSQL
    JdbcCommentRepository --> PostgreSQL
```

Domain models retain the user-role hierarchy and ticket lifecycle rules. The service layer validates requests; repositories handle SQL, row mapping and transaction boundaries. Database credentials are supplied through environment variables, not source code.

## Getting started

Requirements: JDK 17+, Maven, PostgreSQL 16–18. Create a local database named `helpdesk_db` owned by a non-superuser role `helpdesk_app`. See [RUN_RU.md](RUN_RU.md) for detailed Arch Linux setup.

From the repository root:

```bash
psql -h localhost -U helpdesk_app -d helpdesk_db -v ON_ERROR_STOP=1 -f sql/01_schema.sql
psql -h localhost -U helpdesk_app -d helpdesk_db -v ON_ERROR_STOP=1 -f sql/02_seed.sql
printf 'Database password: '; read -rs DB_PASSWORD; echo; export DB_PASSWORD
mvn compile exec:java
mvn exec:java -Dexec.args=list
```

`sql/01_schema.sql` is a one-time initialization script. The second Java command only reads persisted tickets. `DB_URL` and `DB_USER` can override the defaults.

## Testing

```bash
mvn test-compile exec:java -Dexec.mainClass=helpdesk.TransitionChecks -Dexec.classpathScope=test
mvn test-compile exec:java -Dexec.mainClass=helpdesk.IntegrationChecks -Dexec.classpathScope=test
```

The first runner checks all 25 lifecycle transitions without a database. The second requires the initialized local database and exercises CRUD, role checks, filtering, comments, cancellation, and a real foreign-key failure after a status update to demonstrate rollback. It removes its temporary records.

## SQL reports

`sql/03_reports.sql` contains inspection queries and grouped reports. The database includes foreign keys, enums, constraints and indexes. Attachments are represented by a metadata table; file upload is not implemented.

## Scope

This is a console-based educational backend, not a production help desk or an ML application. It runs a predefined scenario rather than an interactive menu. The design demonstrates persistent data access, transaction integrity, separation of concerns, and testable business rules without Spring or Hibernate.
