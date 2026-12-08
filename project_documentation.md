# Project Documentation — Placement History (Use case 8.7)

Setup and run steps are in `readme.md`. This file explains **how the code works**, gives a **demo script**
for the viva, and lists **where to change things** for new or modified features.

---

## 1. Architecture

```
 React (Vite, :3000)                         Spring Boot (:9191)                                 MySQL
 ───────────────────                         ──────────────────────────────────────────────      ─────────────────
 pages/*.jsx  ──>  api/*.js (axios) ──HTTP──>  JwtAuthenticationFilter ──> Controller ──> Service ──> Repository ──> placement_history
                   + Bearer JWT                 (SecurityConfig: RBAC)        │             │          (JPA/JPQL)
                                                                              │             └─> Mapper (Entity -> DTO)
                                                GlobalExceptionHandler <──── exceptions (404/400/409/401/403)
```

Layers in the backend (`ESD_Final_Project/src/main/java/com/hetul/esd_final_project/`):

| Package | Responsibility | Files |
|---|---|---|
| `controller` | REST endpoints only, no logic. `@Valid` checks request bodies. | `AuthController`, `PlacementHistoryController`, `OrganisationController`, `AdminEmployeeController` |
| `service` | Business rules and validation. `@Transactional`. | `AuthService`, `PlacementHistoryService`, `OrganisationService`, `EmployeeService` |
| `repo` | Database access (Spring Data JPA, JPQL queries) | `StudentRepo`, `PlacementRepo`, `PlacementStudentRepo`, `AlumniOrganisationRepo`, `OrganisationRepo`, `DomainRepo`, `SpecialisationRepo`, `EmployeeRepo`, `DepartmentRepo` |
| `entity` | One `@Entity` per table (OR mapping) | `Student`, `Domain`, `Specialisation`, `Organisation`, `Placement`, `PlacementStudent`, `PlacementFilter`, `Alumni`, `AlumniOrganisation`, `Employee`, `Department`, enum `Role` |
| `dto` | What the API receives and returns (entities are never sent directly) | `LoginRequest`, `AuthResponse`, `CurrentUserResponse`, `PlacementHistoryResponse`, `FilterOptionsResponse`, `OrganisationDetailsResponse`, `EmployeeRequest`, `EmployeeResponse`, `DepartmentResponse` |
| `mapper` | Entity → DTO conversion | `PlacementMapper`, `EmployeeMapper` |
| `security` | JWT, Google OAuth handlers, Outreach access rule, JSON 401/403 | `JwtHelper`, `JwtAuthenticationFilter`, `PortalAccessPolicy`, `OAuth2LoginSuccessHandler`, `OAuth2LoginFailureHandler`, `RestAuthenticationEntryPoint`, `RestAccessDeniedHandler` |
| `config` | Spring Security rules, CORS, password encoder | `SecurityConfig`, `PasswordConfig` |
| `exception` | Custom exceptions + one global handler, so expected errors never become a 500 | `GlobalExceptionHandler`, `ErrorResponse`, `ResourceNotFoundException` (404), `BadRequestException` (400), `DuplicateResourceException` (409), `InvalidCredentialsException` (401), `AccessForbiddenException` (403) |

Frontend (`ESD_Frontend/placement_frontend/src/`):

| Folder / file | Responsibility |
|---|---|
| `App.jsx` | All routes. Protected routes are wrapped in `ProtectedRoute`. |
| `context/AuthContext.jsx` | Holds the logged-in user. Login with password or token, and logout. |
| `api/client.js` | Axios instance: adds `Authorization: Bearer <token>`, logs out on 401, `getErrorMessage()` |
| `api/authApi.js`, `api/placementApi.js`, `api/adminApi.js` | One function per backend endpoint |
| `components/ProtectedRoute.jsx` | Frontend RBAC: not logged in → `/login`, not admin → 403 page |
| `components/Navbar.jsx`, `Layout.jsx`, `Alert.jsx` | Shared UI |
| `pages/LoginPage.jsx` | Google button + email/password form |
| `pages/OAuthCallbackPage.jsx` | Receives `?token=` after Google login |
| `pages/PlacementHistoryPage.jsx` | Filters (organisation, year, domain, specialisation, status, search) + table + summary |
| `pages/OrganisationDetailsPage.jsx` | Drives, full placement history, alumni presently working there |
| `pages/ManageEmployeesPage.jsx` | Admin only: add / edit / delete employees, set role |

---

## 2. REST API

| Method & URL | Who | Purpose | Errors |
|---|---|---|---|
| `POST /api/v1/auth/login` | public | Email + password → `{token, user}` | 400 invalid body, 401 wrong credentials, 403 not Outreach |
| `GET /oauth2/authorization/google` | public | Starts Google login (Spring Security) | Redirects to `/login?error=...` |
| `GET /api/v1/auth/me` | ADMIN, USER | Current user | 401 |
| `GET /api/v1/placement-history?organisationId&year&domainId&specialisationId&status&search` | ADMIN, USER | Filtered placement history | 400 bad status/year, 404 unknown org/domain/specialisation |
| `GET /api/v1/placement-history/filters` | ADMIN, USER | Drop-down values | — |
| `GET /api/v1/organisations/{id}` | ADMIN, USER | Drives + history + current alumni | 400 non-numeric id, 404 unknown id |
| `GET /api/v1/admin/employees` | ADMIN | List employees | 403 for USER |
| `POST /api/v1/admin/employees` | ADMIN | Add employee | 400 validation, 404 department, 409 duplicate email |
| `PUT /api/v1/admin/employees/{id}` | ADMIN | Edit employee / role | 400 removing own ADMIN role, 404, 409 |
| `DELETE /api/v1/admin/employees/{id}` | ADMIN | Remove employee | 400 deleting yourself, 404 |
| `GET /api/v1/admin/departments` | ADMIN | Department list | 403 for USER |

Every error has the same JSON shape (`exception/ErrorResponse.java`):
```json
{ "timestamp": "...", "status": 404, "error": "Not Found",
  "message": "Organisation with id 999 not found", "path": "/api/v1/organisations/999" }
```

---

## 3. Key flows

### 3.1 Google OAuth login with RBAC
1. Login page → **Continue with Google** → browser goes to `http://localhost:9191/oauth2/authorization/google`.
2. Spring Security redirects to Google. The user signs in, and Google calls back `/login/oauth2/code/google`.
3. `OAuth2LoginSuccessHandler` reads the Google e-mail → `AuthService.loginWithGoogle(email)`:
   * not in `employees` → redirect `http://localhost:3000/login?error=...not registered...`
   * `PortalAccessPolicy.check()`: role USER and department ≠ Outreach → redirect with *"only Outreach..."*
   * otherwise → `JwtHelper.generateToken()` → redirect `http://localhost:3000/oauth2/callback?token=<JWT>`
4. `OAuthCallbackPage` stores the token, calls `/api/v1/auth/me`, and opens `/placements`.

### 3.2 Every API request
`api/client.js` adds the `Bearer` token → `JwtAuthenticationFilter` verifies the signature and expiry, **loads the employee
from the DB** and sets `ROLE_ADMIN` / `ROLE_USER` → `SecurityConfig` rules (`/api/v1/admin/**` → ADMIN only,
`/api/v1/**` → ADMIN or USER) plus `@PreAuthorize` on `AdminEmployeeController` → controller.
Because the role is read from the DB on every request, an Admin's role change or deletion takes effect immediately.

### 3.3 Placement history with filters
`PlacementHistoryPage` keeps the filters in the URL → `placementApi.getPlacementHistory()` →
`PlacementHistoryController` → `PlacementHistoryService` (validates status/year, checks that the ids exist → 400/404) →
`StudentRepo.searchPlacementHistory()` (one JPQL query; every filter is optional through `:param IS NULL OR ...`) →
`PlacementMapper.toHistoryResponse()`.
*Placed* = `students.placement_id IS NOT NULL`.

### 3.4 Organisation details
`OrganisationService.getOrganisationDetails(id)` → organisation (404 if missing) + `PlacementRepo.findByOrganisationId`
(drives) + `PlacementStudentRepo.findHistoryByOrganisationId` (all applications = placement history) +
`AlumniOrganisationRepo.findCurrentByOrganisationId(id, today)` (alumni with `leaving_date` NULL or in the future).

---

## 4. Demo script for the viva

**A. Normal flow (Normal User)**
1. Log in with the **User Gmail** (`hets0017@gmail.com`, or password login with the same e-mail / `MT2026036`). The badge shows **USER**, and there is no *Manage Employees* link.
2. Placement History shows all 30 students, placed and unplaced, with summary cards.
3. Filter **Graduation year = 2025** and **Status = Unplaced** → 2 students. Clear filters.
4. Filter **Domain = M.Tech CSE (2021-2023)**, then search `verma`.
5. Select **Organisation = Google** → only students placed at Google, plus the banner → **View full placement history & current alumni**.
6. The Google page shows 2 drives, 5 applications (accepted and rejected), and **3 alumni presently working** there.
   (Arjun Rao left Amazon in 2023, so he appears under Google, not Amazon. Open **Amazon** to show this.)
7. Open **Atlassian** (alumni but no campus drives) and **Cisco** (a drive with no selections and no alumni) to show the empty states.

**B. Google OAuth with roles**
1. Log out → log in with the **Admin Gmail** → badge **ADMIN** + **Manage Employees** link.
2. Add an employee (e.g. a third Gmail, department Outreach, role USER) → that account can now log in with Google.
3. Change Hetul Mehta's role to ADMIN → the next request already has admin rights. Change it back.

**C. Exception flow**
| Action | Result |
|---|---|
| Google login with a Gmail **not** in `employees` | Login page: *"The Google account … is not registered as an employee"* |
| Password login `accounts.user@example.com` / `MT2026036` | 403: *"only Outreach department employees can view placement history"* |
| Wrong password | 401: *"Invalid email or password"* (does not reveal which one was wrong) |
| Empty or invalid e-mail in the login form | Field-level validation messages |
| As USER open `http://localhost:3000/admin/employees` | 403 *Access denied* page (the API also returns 403) |
| Open `http://localhost:3000/organisations/999` | *"Organisation with id 999 not found"* (404 from the API, shown nicely) |
| Admin adds an employee with an existing e-mail | 409: *"An employee with email … already exists"* |
| Admin adds an employee with invalid e-mail / short password / no department | 400 with a message under each field |
| Admin tries to delete themselves / remove their own ADMIN role | 400 with an explanation |
| Stop the backend and click a filter | *"Cannot reach the server…"* |
| Edit the token in DevTools → Local Storage (`placement_token`) and refresh | Logged out: *"Invalid authentication token"* |
| Browser API calls: `http://localhost:9191/api/v1/placement-history?year=abc` | 400 JSON (401 without a token). Never a 500 |

---

## 5. Where to change what

| If you want to… | Change |
|---|---|
| **Add a new filter** (e.g. by CGPA) | `StudentRepo.searchPlacementHistory` (add `AND (:minCgpa IS NULL OR s.cgpa >= :minCgpa)`), `PlacementHistoryService.getPlacementHistory` (new parameter + validation), `PlacementHistoryController` (new `@RequestParam`), `PlacementHistoryPage.jsx` (new `<select>`/`<input>` + add the key to `FILTER_KEYS`). |
| **Show a new column** in the history table | `PlacementHistoryResponse` (new field) → `PlacementMapper.toHistoryResponse` → `PlacementHistoryPage.jsx` (`<th>` + `<td>`). |
| **Add a column to a table** | New `database/alter_xxx.sql` (`ALTER TABLE ... ADD COLUMN`) → field + `@Column` in the entity → DTO / mapper / UI if it should be shown. |
| **Add a new table / entity** | `create_` (table) + `alter_` (FKs) + `insert_` (data) → new `@Entity` in `entity/` → `JpaRepository` in `repo/` → service → controller → `api/*.js` → page. |
| Change **who can log in** (department rule) | `app.allowed-department` in `application.properties`; logic in `security/PortalAccessPolicy.java`. |
| **Add a new role** (e.g. VIEWER) | `entity/Role.java`, `CHECK` constraint in `alter_` script, URL rules in `config/SecurityConfig.java`, `@PreAuthorize` annotations, `ProtectedRoute.jsx` / `Navbar.jsx`. |
| Make an endpoint **admin-only** | Put it under `/api/v1/admin/**` (rule in `SecurityConfig`) or add `@PreAuthorize("hasRole('ADMIN')")`. |
| Add a **new error case** | Throw one of the custom exceptions (or a new one) in the service, and map it in `GlobalExceptionHandler` to the right HTTP status. |
| Change **validation rules** | Annotations in `dto/EmployeeRequest.java`, `dto/LoginRequest.java`. Matching client-side checks in `ManageEmployeesPage.jsx` / `LoginPage.jsx`. |
| Change "**presently working**" logic | `AlumniOrganisationRepo.findCurrentByOrganisationId`. |
| Change the **definition of placed** | `StudentRepo.searchPlacementHistory` (status condition) and `Student.isPlaced()`. |
| Change **ports / URLs** | Backend `server.port` and `app.frontend-url` in `application.properties`; frontend `vite.config.js` (port) and `VITE_API_URL` (`.env`); Google Console redirect URI. |
| Change **DB credentials** | `spring.datasource.*` in `application.properties`. |
| Change **token lifetime / secret** | `app.jwt.expiration-ms`, `app.jwt.secret` in `application.properties`. |
| Change the **sample data** | `database/insert_placement_history.sql`, then re-run the 3 scripts (the API tests also use it, so run `mvnw test`). |
| Change **look & feel** | `src/index.css`. |

---

## 6. Tests

`ESD_Final_Project/src/test/java/com/hetul/esd_final_project/PlacementHistoryApiTest.java`: 40 end-to-end API tests
(MockMvc → controller → service → repository → H2 in MySQL mode loaded with the real `database/*.sql` scripts):
login (success, 400, 401, 403), security (401 no/bad token, 403 USER on admin API, 404 unknown URL),
every filter, invalid filters (400/404), organisation details (current alumni only, empty states, 404),
and admin employee management (create, 409 duplicate, 400 validation, 404 department, role change takes effect immediately,
cannot delete or demote yourself, deleted user loses access).
