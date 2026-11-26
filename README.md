# CareerHub

CareerHub is a full-stack job portal in one repository. The React/Vite frontend calls a Spring Boot REST API, which authenticates users with JWTs and persists data in PostgreSQL.

## Architecture

```mermaid
flowchart LR
    Browser["Browser / React UI"] -->|"HTTP + Bearer JWT"| API["Spring Boot API :8088"]
    API --> Security["Spring Security + JWT"]
    API --> Services["User, Company, Job, Application services"]
    Services --> Repositories["Spring Data JPA"]
    Repositories --> DB[("PostgreSQL :5432")]
```

In Docker Compose, PostgreSQL and the backend communicate over the Compose network. The frontend is served on `http://localhost:3000`; browser API requests go to `http://localhost:8088`. `localhost` in the frontend API URL refers to the browser host, not the frontend container.

## Repository structure

```text
Frontend/
  CarrierHub-Frontend/
    src/
      api/              Shared API request helper
      components/       Navigation and protected-route components
      context/          Authentication state
      pages/            React screens
    Dockerfile          Vite build + Nginx static serving
    .dockerignore
    package.json
src/
  main/
    java/com/careerHub/
      config/           Security, JWT, and CORS configuration
      controller/       REST endpoints
      dto/              Request and response models
      entity/           JPA entities
      exception/        Domain exceptions and API error handling
      repository/       Spring Data repositories
      service/          Business logic
    resources/
      application.properties
  test/
    java/com/careerHub/  Backend tests
Dockerfile              Backend image
docker-compose.yml       PostgreSQL, backend, and frontend services
```

## Features

- Public registration and login; public registration accepts `JOB_SEEKER` and `EMPLOYER`.
- BCrypt password hashing and signed JWT authentication.
- Company and job management, job searching, job applications, and employer application-status updates.
- PostgreSQL persistence using Spring Data JPA and Hibernate.
- Frontend protected routes and role-aware navigation. Backend authorization remains authoritative; frontend role checks are only for user experience.

## Prerequisites

- JDK 17 for local backend development.
- Node.js 22.12 or later and npm for local frontend development.
- Docker Desktop with Docker Compose for the containerized setup.

## Environment variables and secrets

Copy the root `.env.example` to `.env` for Compose and replace its placeholder values:

```powershell
Copy-Item .env.example .env
```

Compose requires:

| Variable | Used by | Purpose |
|---|---|---|
| `DB_PASSWORD` | PostgreSQL and backend containers | Database password |
| `JWT_SECRET` | Backend only | HMAC signing secret; provide at least 32 bytes |
| `VITE_API_URL` | Frontend image build (optional) | Public browser-facing API base URL; defaults to `http://localhost:8088` |

`VITE_API_URL` is compiled into the frontend and visible to every browser user. It must contain only the API base URL, never a password, JWT signing key, private API key, or other secret. For a deployed site, set it to the publicly reachable HTTPS API origin and rebuild the frontend image.

The frontend's `Frontend/CarrierHub-Frontend/.env.example` is for local Vite development. Copy it to `.env` in that directory and change only `VITE_API_URL` if needed. Environment files, build output, dependencies, logs, and common key/certificate files are excluded by Git ignore rules. Do not commit real `.env` files.

For running the backend outside Compose, set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, and `JWT_SECRET` in the backend process environment. The database and JWT secrets must never be placed in frontend variables.

## Run locally

### Backend

Start a local PostgreSQL instance with a `careerhub` database, then set the backend variables in PowerShell (replace the example values locally):

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/careerhub"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "<your-local-database-password>"
$env:JWT_SECRET = "<your-random-secret-at-least-32-bytes>"
.\mvnw.cmd spring-boot:run
```

The API listens on port `8088`.

### Frontend

In a second terminal:

```powershell
Set-Location Frontend\CarrierHub-Frontend
Copy-Item .env.example .env
npm ci
npm run dev
```

Vite serves the UI at `http://localhost:5173`. Its default API base URL is `http://localhost:8088`.

## Authentication and CORS

1. Register with `POST /api/user` using role `JOB_SEEKER` or `EMPLOYER`.
2. Log in with `POST /api/user/login`. The response contains a signed JWT and the user's role.
3. The frontend stores the JWT and role in browser `localStorage` and sends protected API requests with `Authorization: Bearer <token>`.
4. The backend validates the signature and expiry and enforces role and ownership checks. Tokens expire after one hour.

The backend CORS allowlist includes the local Vite origin `http://localhost:5173` and the Compose-served UI origin `http://localhost:3000`; allowed API methods include `OPTIONS` for browser preflight requests.

## REST API

| Method | Path | Access / purpose |
|---|---|---|
| `POST` | `/api/user` | Public registration |
| `POST` | `/api/user/login` | Public login; returns JWT |
| `GET` | `/api/company/` and `/api/company/{id}` | Authenticated company listing/details |
| `POST` | `/api/company/` | Employer creates a company |
| `PUT`, `DELETE` | `/api/company/{id}` | Admin-only company management |
| `GET` | `/api/jobs` and `/api/jobs/{id}` | Authenticated job listing/details |
| `POST` | `/api/jobs` | Employer creates a job |
| `PUT`, `DELETE` | `/api/jobs/{id}` | Employer manages an owned job |
| `POST` | `/api/application` | Job seeker applies |
| `GET` | `/api/application` | Authenticated user's applications |
| `GET` | `/api/application/employer` | Employer views applications for owned jobs |
| `GET` | `/api/application/{id}` | Applicant or owning employer views an application |
| `PUT` | `/api/application/{applicationId}/status` | Employer updates an application status |

Public registration does not create administrator accounts; provision administrators through a trusted, out-of-band process.

## Docker Compose

Create and edit the root `.env` as described above, then build and start all three services:

```powershell
docker compose up --build
```

- Frontend: `http://localhost:3000`
- Backend API: `http://localhost:8088`
- PostgreSQL: `localhost:5432`

Compose builds the backend from the root `Dockerfile` and the frontend from `Frontend/CarrierHub-Frontend/Dockerfile`; it does not depend on a prebuilt external frontend image. PostgreSQL has a health check, and the backend waits for it before starting. The named `careerhub-data` volume persists database data.

Stop the services with `docker compose down`. This keeps the database volume. Do not use `docker compose down -v` unless you intend to delete the persisted database.

## Database notes

Hibernate is configured with `ddl-auto=update`, which is convenient for development. Use an explicit schema migration strategy for production.

## Tests and builds

From the repository root, run backend tests with:

```powershell
.\mvnw.cmd test
```

The full backend suite starts the Spring application context and needs a reachable PostgreSQL database with valid `SPRING_DATASOURCE_*` settings.

Run the frontend production build with:

```powershell
Set-Location Frontend\CarrierHub-Frontend
npm ci
npm run build
```

