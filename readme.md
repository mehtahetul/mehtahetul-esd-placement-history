# Placement History

A module of an Academic ERP that lets employees of the **Outreach department** sign in and view the placement history of all placed and unplaced students, filter it by organisation, graduation year, domain and more, and open any organisation to see its full placement history together with the **alumni presently working there**.

Built as the mini project for *Enterprise Software Development* (use case 8.7).

---

## Features

- **Google OAuth 2.0 login** (plus optional e-mail / password login), issuing a stateless JWT valid for one hour
- **Role-based access control** with two roles: **Admin** and **Normal User** (Normal Users must belong to the Outreach department)
- **Placement history** of every student with status, organisation, profile and CTC, plus summary cards (placement rate, average and highest CTC)
- **Combinable filters**: organisation, graduation year, domain, specialisation, status and name / roll-number search, kept in the URL
- **Organisation details**: placement drives (applicants, selections), full application history and current alumni
- **Employee management** (Admin only): add, edit and delete employees, set role and department
- **Validation and error handling** at every layer: expected errors return clear JSON messages with the right status code, never HTTP 500

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | React 19, Vite 7, React Router 7, Axios |
| Backend | Java 17+, Spring Boot 3.5 (Web, Data JPA, Validation, Security, OAuth2 Client), JJWT |
| Database | MySQL 8, Spring Data JPA / Hibernate |
| Tests | JUnit 5, Spring MockMvc, H2 (in-memory, loads the real SQL scripts) |
| Build | Maven Wrapper, npm |

## Architecture

```
React SPA (port 3000)
   │  HTTP + Bearer JWT
   ▼
Spring Boot API (port 9191)
   JwtAuthenticationFilter → SecurityConfig (RBAC)
   → Controller → Service → Repository (JPA) → MySQL
   DTOs + mappers at the boundary · GlobalExceptionHandler for all errors
   ▲
   └── Google OAuth 2.0 (sign-in redirect and callback)
```

## Project structure

```
.
├── ESD_Final_Project/               Spring Boot backend
│   └── src/main/java/com/hetul/esd_final_project/
│       ├── controller/              REST endpoints (/api/v1/...)
│       ├── service/                 business rules and validation
│       ├── repo/                    Spring Data JPA repositories
│       ├── entity/                  one @Entity per table
│       ├── dto/  mapper/            request / response records and entity → DTO mapping
│       ├── security/                JWT filter, OAuth2 handlers, access policy
│       ├── config/                  security rules, CORS, password encoder
│       └── exception/               custom exceptions and GlobalExceptionHandler
├── ESD_Frontend/placement_frontend/ React frontend (pages, components, api/ clients)
├── database/                        create_, alter_ and insert_ SQL scripts
├── Database_Design_Placement_History.pdf   class diagram, OR mapping, scripts
└── project_documentation.md         code walkthrough, demo flow, where to change what
```

## API overview

All endpoints are under `/api/v1` and, except login, need `Authorization: Bearer <JWT>`.

| Method | Endpoint | Access |
|---|---|---|
| POST | `/auth/login` | Public |
| GET | `/oauth2/authorization/google` | Public (starts Google login) |
| GET | `/auth/me` | Admin, User |
| GET | `/placement-history` (filters as query parameters) | Admin, User |
| GET | `/placement-history/filters` | Admin, User |
| GET | `/organisations/{id}` | Admin, User |
| GET, POST | `/admin/employees` | Admin |
| PUT, DELETE | `/admin/employees/{id}` | Admin |
| GET | `/admin/departments` | Admin |

Error codes for each endpoint and the main request flows are described in `project_documentation.md`.

---

## Getting started

### Prerequisites

- **Java 17+** (e.g. Temurin from https://adoptium.net)
- **Node.js 22+** (https://nodejs.org)
- **MySQL 8** running on `localhost:3306`
- Maven is **not** needed; the project includes the Maven wrapper (`mvnw`)

### 1. Create the database

Run the three scripts **in this order**:

```sql
CREATE DATABASE IF NOT EXISTS placement_history;
USE placement_history;
SOURCE database/create_placement_history.sql;   -- tables, keys, NOT NULL / UNIQUE
SOURCE database/alter_placement_history.sql;    -- extra columns, foreign keys, checks, indexes
SOURCE database/insert_placement_history.sql;   -- sample data (30 students, 12 organisations, ...)
```

Running them again resets the database to the sample data.

Then set your MySQL credentials in `ESD_Final_Project/src/main/resources/application.properties`
(`spring.datasource.username` / `spring.datasource.password`).

### 2. Configure Google OAuth

1. In the [Google Cloud Console](https://console.cloud.google.com), create a project and an **OAuth client ID** of type **Web application**:
   - Authorised JavaScript origin: `http://localhost:3000`
   - Authorised redirect URI: `http://localhost:9191/login/oauth2/code/google`
2. On the OAuth consent screen, add the Google accounts you will use as **test users**.
3. Create `ESD_Final_Project/src/main/resources/application-local.properties` (git-ignored):
   ```properties
   spring.security.oauth2.client.registration.google.client-id=<your-client-id>
   spring.security.oauth2.client.registration.google.client-secret=<your-client-secret>
   ```
   or set the environment variables `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`.
4. Register your two Google accounts as employees, one Admin and one Normal User. Either edit employees 1 and 2 in
   `database/insert_placement_history.sql` before running it, or afterwards:
   ```sql
   UPDATE employees SET email = '<admin-google-account>' WHERE employee_id = 1;  -- ADMIN
   UPDATE employees SET email = '<user-google-account>'  WHERE employee_id = 2;  -- USER (Outreach)
   ```
   More employees can be added later from **Manage Employees** in the app (Admin only).

### 3. Run

Backend (port 9191):
```bash
cd ESD_Final_Project
./mvnw spring-boot:run          # Windows: .\mvnw.cmd spring-boot:run
```

Frontend (port 3000), in a second terminal:
```bash
cd ESD_Frontend/placement_frontend
npm install                     # first time only
npm start
```

Open **http://localhost:3000** and sign in with Google. The ports are fixed because the Google redirect URI and CORS depend on them.

The seeded employees can also sign in with e-mail and password; the password is noted in the comment above the employees
in `database/insert_placement_history.sql`. Employee 3 belongs to the Accounts department, so its login is refused (403), which
demonstrates the Outreach-only rule.

### Run the tests

```bash
cd ESD_Final_Project
./mvnw test                     # Windows: .\mvnw.cmd test
```

40 API tests run against an in-memory H2 database loaded with the real scripts from `database/`, so no MySQL is needed.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `Communications link failure` on backend start | MySQL is not running. |
| `Access denied for user 'root'@'localhost'` | Wrong credentials in `application.properties`. |
| `Unknown database 'placement_history'` | Run the database scripts (step 1). |
| `Port 9191 / 3000 is already in use` | Stop the other process; the ports must stay the same. |
| Google `Error 400: redirect_uri_mismatch` | The redirect URI must be exactly `http://localhost:9191/login/oauth2/code/google`. |
| Google `Access blocked: app has not completed verification` | Add the account as a test user on the consent screen. |
| *"The Google account … is not registered as an employee"* | Expected for unknown accounts; add the e-mail to `employees`. |
| *"Cannot reach the server"* in the app | The backend is not running on port 9191. |
| Windows: `running scripts is disabled on this system` (npm) | Run `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned` once, or use `npm.cmd`. |
| Mac / Linux: `permission denied: ./mvnw` | `chmod +x mvnw` |
