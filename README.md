# Online Banking

A Spring Boot server-rendered demonstration application for basic customer banking operations. Users can register, open accounts, and submit deposits, withdrawals, and transfers. The current UI does not yet provide an account dashboard or transaction history. This project is not intended for production use or real funds.

## Architecture

- Spring MVC controllers serve Thymeleaf pages and bind input to request DTOs.
- Jakarta Bean Validation checks submitted values, with domain checks repeated in the service layer.
- Banking services coordinate operations using Spring Data JPA repositories and database transactions.
- PostgreSQL stores users and accounts; Hibernate currently updates the schema at startup.
- Spring Security provides session-based form login and BCrypt password hashing.

## Implemented features

- User registration and sign-in.
- Open an account with a generated 12-digit account number and a zero or positive initial balance.
- Deposit, withdraw, and transfer money between existing accounts.
- Transaction amounts use `BigDecimal`, allow at most two fractional digits, and must be positive (an initial deposit may be zero).
- Signed-in users can operate only on their own accounts. A transfer destination may belong to another user.
- Account row locks serialize balance changes, and an entity version provides an additional stale-update guard.

Account listing and balance display, transaction history/statements, account closing, administrator features, and persisted user roles are not implemented.

## Security approach

- `/signup` and `/login` are public; application banking pages require authentication.
- The authenticated Spring Security principal supplies the username used for account ownership checks. Client-submitted user IDs or ownership claims are not accepted.
- Source-account ownership is checked for deposits, withdrawals, and outgoing transfers. A transfer destination must exist; the current model has no account status to check.
- Spring Security CSRF protection remains enabled for form submissions.
- Passwords are stored using BCrypt. Registration requires an 8-character minimum, a maximum of 72 UTF-8 bytes, and a username of 3–50 characters.
- The database unique constraints remain authoritative for account numbers and usernames.

## PostgreSQL setup

Install and start PostgreSQL, then create the application database:

```sql
CREATE DATABASE onlinebanking;
```

The default local connection in `src/main/resources/application.properties` uses `localhost:5432/onlinebanking` and the `postgres` username. Set credentials through environment variables rather than committing a password:

PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/onlinebanking"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "<your-local-password>"
```

Environment variables override the corresponding Spring datasource properties. The application listens on port `8181` by default.

## Run the application

From the project root, with Java 22 and the PostgreSQL server/database available:

```powershell
.\mvnw.cmd spring-boot:run
```

Open <http://localhost:8181>, register a user, and sign in.

## Run tests

```powershell
.\mvnw.cmd test
```

Tests activate the `test` profile and use an isolated in-memory H2 database; they do not require a running PostgreSQL server.
The current tests cover amount validation, ownership checks, transfers and rollback, concurrent withdrawals, and selected authenticated MVC behavior. The concurrency test runs against H2 and does not replace PostgreSQL-specific integration testing.

## Important technical decisions

- Amounts and persisted account balances use `BigDecimal` with precision 14 and scale 2, avoiding binary floating-point calculations.
- A database pessimistic write lock is taken before reading a balance for change. Transfers lock both accounts in account-number order to avoid opposing transfers acquiring locks in inconsistent order.
- Transfers update both accounts in one transaction; a failure leaves both unchanged.
- The service enforces amount and account ownership rules even when called outside MVC validation.

## Known limitations and planned improvements

- This is a demonstration system, not a production banking platform. It lacks a transaction ledger, audit trail, idempotency protection, and reconciliation.
- Administrator operations and role management are not implemented.
- Hibernate `ddl-auto=update` is retained for local convenience; use versioned database migrations before deployment.
- Expand integration/security coverage to signup/login, error rendering, and concurrency behavior against PostgreSQL.
- Add account lifecycle/state rules and stronger database-level monetary constraints before extending transaction features.
