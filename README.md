# BenefitSync

BenefitSync is a sample employee benefits app: employees log in to choose health, dental and vision plans and see their monthly cost, and admins see enrollment statistics.

[![CI](https://github.com/Shiv-0401/BenefitSync/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Shiv-0401/BenefitSync/actions/workflows/ci.yml)

![Employee dashboard](docs/screenshots/employee-dashboard.png)

- **Frontend:** React 18, Vite, Bootstrap, Recharts
- **Backend:** Java 21, Spring Boot 3.5, Spring Security (JWT), Spring Data JPA, Flyway
- **Database:** H2 in a local file by default; PostgreSQL with the `postgres` profile

## Architecture

```mermaid
flowchart LR
    subgraph Browser
        UI["React app<br/>(Vite, port 5173)"]
        SS[("sessionStorage<br/>token + user")]
        UI <--> SS
    end

    subgraph API["Spring Boot API (port 8080)"]
        direction TB
        SEC["Spring Security filter<br/>checks every request: JWT signature,<br/>expiry, and role per route"]
        AUTH["AuthController<br/>POST /api/auth/login<br/>BCrypt password check, issues 1-hour JWT"]
        CTRL["BenefitController<br/>plans, enrollment, admin stats<br/>(employee id taken from the token)"]
        SVC["Services<br/>cost, plan-slot and date rules"]
        REPO["Spring Data JPA repositories"]
        FLY["Flyway migrations<br/>V1 schema, V2 sample data, V3 users"]
        SEC --> AUTH
        SEC --> CTRL
        AUTH --> REPO
        CTRL --> SVC --> REPO
    end

    DB[("H2 file (default)<br/>or PostgreSQL")]

    UI -- "username + password" --> SEC
    UI -- "Authorization: Bearer token" --> SEC
    REPO --> DB
    FLY -- "runs at startup" --> DB
```

Login is checked on the server. Every request except `POST /api/auth/login` must carry a valid token, and the Spring Security filter checks its signature, its expiry and the role the route requires before any controller runs. The React app also hides pages the user's role can't use, but that only shapes the screen; the server applies the same rules either way.

## Running locally (H2, the default)

**You need** Java 21, Maven 3.9 or newer, and Node.js 20 or newer. CI uses Node 24. No database server is needed.

**1. Backend** (http://localhost:8080):

```bash
cd BenefitSync
cp .env.example .env
# Edit .env: set DEMO_ADMIN_PASSWORD and DEMO_EMPLOYEE_PASSWORD (8+ characters each).
set -a; source .env; set +a

cd backend
mvn spring-boot:run
```

On first start, Flyway creates the database in `backend/data/` and loads the sample data. Demo logins are created only if the two `DEMO_*` passwords are set:

- `admin`
- `maya.patel`, `jordan.lee`, `avery.johnson`, `sofia.garcia`, `noah.kim`

Existing users are never changed. To start over with the sample data, stop the backend and delete `backend/data/`.

**2. Frontend** (http://localhost:5173), in a second terminal:

```bash
cd BenefitSync/frontend
npm ci
npm run dev
```

`npm run dev` listens on all network interfaces (`--host 0.0.0.0`). The API only accepts browser requests from `http://localhost:5173`, so open the app at that address.

## Running with PostgreSQL

Create a database and a user, then start the backend with the `postgres` profile:

```bash
cd BenefitSync/backend
export SPRING_PROFILES_ACTIVE=postgres
export DB_URL=jdbc:postgresql://localhost:5432/benefitsync
export DB_USERNAME=benefitsync
export DB_PASSWORD='<your database password>'
export JWT_SECRET="$(openssl rand -base64 48)"   # required with this profile
mvn spring-boot:run
```

The same Flyway migrations run on PostgreSQL. The test suite runs against PostgreSQL in CI. Starting the app itself with this profile isn't part of CI.

## Environment variables

| Variable | Used for | Default |
|---|---|---|
| `DEMO_ADMIN_PASSWORD` | Creates the `admin` login at startup (8+ characters) | unset: no admin login |
| `DEMO_EMPLOYEE_PASSWORD` | Creates one login per sample employee (8+ characters) | unset: no employee logins |
| `JWT_SECRET` | Key that signs login tokens (HS256, at least 32 bytes) | H2 profile: random per run. `postgres` profile: required |
| `BENEFITSYNC_H2_PATH` | Location of the H2 database file | `./data/benefitsync`, relative to `backend/` |
| `SPRING_PROFILES_ACTIVE` | Set to `postgres` to use PostgreSQL | unset (H2) |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL connection (`postgres` profile) | `DB_PASSWORD` has no default |
| `VITE_API_BASE_URL` | API address used by the frontend | `http://localhost:8080/api` |

The backend refuses to start if `JWT_SECRET` is shorter than 32 bytes. `.env` is gitignored; `BenefitSync/.env.example` lists the variables without values.

## API

| Method and route | Who may call it | What it does |
|---|---|---|
| `POST /api/auth/login` | Anyone | Checks username and password; returns a token that is valid for 1 hour |
| `GET /api/plans` | Any logged-in user | Health, dental and vision plan catalog |
| `GET /api/enrollment/current` | `EMPLOYEE` | The caller's own enrollment (404 if none yet) |
| `POST /api/enrollment` | `EMPLOYEE` | Saves the caller's plan choices and returns the monthly cost |
| `GET /api/admin/stats` | `ADMIN` | Totals, most popular plans, average cost by department |

How errors work:
- **Login required:** a missing, expired or altered token returns 401.
- **Wrong role:** a valid token on a route for the other role returns 403.
- **Failed login:** a wrong username and a wrong password return the same message.
- **Bad input:** missing fields, an unknown plan, a plan in the wrong slot (for example a dental plan as the health plan) or invalid JSON returns 400, and nothing is saved.
- **Someone else's ID:** sending another employee's `employeeId` returns 403 and changes nothing.

## Testing

```bash
cd BenefitSync/backend
mvn test
```

There are 20 tests. JUnit runs test classes and methods in random order. Each integration test creates its own users with random passwords and rolls back its changes, so tests don't depend on each other, on the order they run in, or on today's date.

**Unit tests (8):** no Spring, no database.
- **Enrollment rules:** the cost is the exact sum of the three plans, coverage starts on the first of next month (including across a year end), a plan in the wrong slot is rejected, and an unknown plan is rejected.
- **Admin statistics:** plan counts, the most popular plan, and the average cost per department.
- **Signing key:** a missing or too-short `JWT_SECRET` is refused.

**Integration tests (12):** real HTTP endpoints, the real security rules, and a database built by the Flyway migrations.
- **Login:** a successful login gives a 1-hour token, and a wrong username and a wrong password get identical errors.
- **Tokens:** every route except login needs a token, and expired or altered tokens are rejected.
- **Roles:** each role is kept to its own routes, and an admin can load the dashboard.
- **Ownership:** employees see only their own enrollment, and sending another employee's ID changes nothing.
- **Input and storage:** bad input is rejected with nothing saved, a first enrollment adds a row while re-enrolling updates it, and the database itself refuses a second enrollment for the same employee.

Locally, the integration tests use an in-memory H2 database.

**CI** ([`.github/workflows/ci.yml`](.github/workflows/ci.yml)) runs on every push and pull request:
- **Backend:** Java 21 runs all 20 tests against a PostgreSQL 16 container. A test-only check makes every integration test fail if the tests end up on any database other than PostgreSQL. The job also prints Flyway's migration history from PostgreSQL.
- **Frontend:** Node 24 runs `npm ci`, lint and build.

## Design decisions

1. **Flyway owns the database schema, and Hibernate only checks it.** Every table change is a numbered SQL file that runs once, in order, on H2 and on PostgreSQL alike. If the Java entities and the tables ever disagree, the app refuses to start instead of failing later.
2. **The employee always comes from the login token, never from the request body.** A user can't act as someone else by editing the data they send. A request that names a different employee is refused with 403.
3. **Login uses short-lived signed tokens instead of server sessions.** The server stores no session state, and each request is checked from the token alone. The trade-off is that a token stays valid until its hour ends; see Limitations.
4. **The database guards the money and the one-enrollment rule.** Costs are stored as exact decimals (`NUMERIC(10,2)`), so there's no rounding drift. A unique constraint allows one current enrollment per employee, so two requests at the same moment can't create a duplicate.

## Limitations

- **No login rate limit.** Repeated wrong passwords are not slowed down or blocked.
- **No server-side logout.** Logging out clears the token in the browser, but a copied token keeps working until it expires (up to 1 hour).
- **Sample data only.** There are 5 employees and 7 plans, loaded by a migration with a fixed effective date of 2027-01-01. There's no way to manage employees, plans or users through the app, and only the current enrollment is kept, with no history.
- **Not deployed.** It runs locally, and the tests run in CI; there's no hosted version and no production configuration.
- **Token storage.** The token lives in `sessionStorage`, so any script running on the page could read it.

## Screenshots

| Login | Enrollment form |
|---|---|
| ![Login page](docs/screenshots/login.png) | ![Enrollment form](docs/screenshots/enrollment.png) |

![Admin dashboard](docs/screenshots/admin-dashboard.png)

## Project layout

```text
.github/workflows/ci.yml        CI: backend tests on PostgreSQL, frontend lint and build
docs/screenshots/               Images used in this README
BenefitSync/
  .env.example                  Environment variables, without values
  backend/                      Spring Boot API
    src/main/java/.../security/ Login, tokens, access rules
    src/main/resources/db/migration/  Flyway SQL migrations
    src/test/                   Unit and integration tests
  frontend/                     React app
    src/auth/                   Session, login state, role-guarded routes
```
