# Expense Tracker

A multi-user Expense Tracker built with Java 17, Spring Boot, Spring Security, Spring Data JPA, Hibernate, MySQL, HTML, CSS and JavaScript.

## Features
- Registration, login and logout
- BCrypt password hashing and session-based authentication
- HttpOnly, SameSite session cookie and CSRF protection
- User-specific transaction listing, creation and deletion
- MySQL aggregate query for income, expenses and balance
- Input validation and clear HTTP error responses

## Architecture
The application uses Controller, Service, Repository, Entity and DTO layers. The authenticated principal identifies the current user. Every transaction is linked to one user through a non-null foreign key. Reads, deletes and financial summaries are filtered by that authenticated user's database ID; the browser never supplies an owner ID.

## Database setup
For a new or empty development database, run schema.sql in MySQL Workbench. The previous single-user schema did not have a user_id column. Do not assume that running the new schema over valuable existing data migrates old transactions safely. Back up existing data and decide which account owns legacy records before applying a reviewed migration. Hibernate ddl-auto=update is not a replacement for a data migration.

Configure DB_URL (default jdbc:mysql://localhost:3306/expense_tracker), DB_USERNAME, DB_PASSWORD. Set SESSION_COOKIE_SECURE=true when deploying over HTTPS.

## Run locally
Prerequisites: JDK 17+, Maven and MySQL Server.
1. Create a fresh expense_tracker database using schema.sql.
2. Set database environment variables.
3. Run mvn clean spring-boot:run from the project root.
4. Open http://localhost:8080 and register an account.

## Authentication API
| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/auth/csrf | Initialise CSRF token |
| POST | /api/auth/register | Register account |
| POST | /api/auth/login | Authenticate and create session |
| GET | /api/auth/me | Current user's email |
| POST | /api/auth/logout | End session |

## Transaction API
All transaction endpoints require authentication.
| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/transactions | List current user's transactions |
| GET | /api/transactions/summary | Return current user's financial summary |
| POST | /api/transactions | Create a transaction for current user |
| DELETE | /api/transactions/{id} | Delete only a transaction owned by current user |

Example request:
{
  "description": "Monthly salary",
  "amount": 25000.00,
  "type": "income"
}

Amounts must be positive, have at most two decimal places and fit DECIMAL(10,2). Descriptions cannot be blank or exceed 100 characters. An optional transactionDate uses yyyy-MM-dd'T'HH:mm:ss and cannot be in the future. If omitted, the server supplies the current date and time. Invalid JSON, dates and enum values return 400.

## Financial summary
GET /api/transactions/summary uses a MySQL SUM/CASE aggregate query filtered by the authenticated user_id. The browser displays the returned totalIncome, totalExpense and balance values rather than calculating authoritative totals itself.

## Error behaviour
- 400: invalid input, malformed JSON, date or transaction type
- 401: unauthenticated request or invalid credentials
- 403: CSRF validation failure
- 404: transaction does not exist for the current user; the same response is used for another user's transaction to avoid disclosing its existence
- 409: email address already registered

Passwords are stored as BCrypt hashes. Use HTTPS in production and set SESSION_COOKIE_SECURE=true. Before production deployment, add rate limiting, account recovery, email verification, Flyway/Liquibase migrations, integration/security tests and monitoring.