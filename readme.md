# Placement History — ESD Mini Project (Use case 8.7)

> Allow the employee of the Outreach department to log in and view the history of all placed / unplaced students.
> Provide an interface to filter the details by organisation, year, domain etc. On selection of an organisation,
> show all of its placement history along with the alumni presently working there.

| Part | Technology | Folder |
|---|---|---|
| Backend | Java 17+, Spring Boot 3.5, Spring Security, Google OAuth2, JWT, Spring Data JPA | `ESD_Final_Project/` |
| Frontend | React 19 + Vite 7, React Router, Axios | `ESD_Frontend/placement_frontend/` |
| Database | MySQL 8 (`placement_history`) | `database/` |
| DB design (Deliverable #2) | Class diagram, OR mapping, scripts | `Database_Design_Placement_History.pdf` |
| Code walkthrough, demo script, "where to change what" | — | `project_documentation.md` |

Ports: **backend http://localhost:9191**, **frontend http://localhost:3000** (both are fixed, Google and CORS depend on them).

---

## 1. Install the prerequisites (one time)

| Tool | Version | Windows | Mac |
|---|---|---|---|
| **Java JDK** | 17 or newer | Install *Temurin 21 LTS* (`.msi`) from https://adoptium.net | Install *Temurin 21 LTS* (`.pkg`) from https://adoptium.net, **or** `brew install --cask temurin@21` |
| **Node.js** | 22 LTS or newer | Install the *LTS* `.msi` from https://nodejs.org | Install the *LTS* `.pkg` from https://nodejs.org, **or** `brew install node@22` |
| **MySQL Server** | 8.x | See 1.1 | See 1.2 |
| Maven | — | Not needed (the project includes the Maven wrapper `mvnw`) | Not needed |

Check in a **new** terminal (PowerShell on Windows, Terminal on Mac):
```
java -version      # 17 or higher
node -v            # v22.12 or higher
npm -v
```

### 1.1 MySQL on Windows
1. Download **MySQL Community Server 8.4 LTS** (Windows MSI) from https://dev.mysql.com/downloads/mysql/ and run it.
   Optionally also install **MySQL Workbench** from https://dev.mysql.com/downloads/workbench/.
2. In the configuration wizard: keep port **3306**, choose *Use Strong Password Encryption*,
   set the **root password to `MT2026036`**, and keep *Configure MySQL Server as a Windows Service* (starts automatically).
3. The `mysql` command is not on the PATH by default. Either add `C:\Program Files\MySQL\MySQL Server 8.4\bin`
   to the PATH (Windows search → "Edit the system environment variables" → Environment Variables → Path → New),
   or call it with the full path:
   ```powershell
   & "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -p
   ```

### 1.2 MySQL on Mac
Option A (Homebrew):
```bash
brew install mysql@8.4
brew services start mysql@8.4
echo 'export PATH="$(brew --prefix mysql@8.4)/bin:$PATH"' >> ~/.zshrc && source ~/.zshrc
mysql -u root          # a fresh Homebrew install has no root password
```
then inside the `mysql>` prompt:
```sql
ALTER USER 'root'@'localhost' IDENTIFIED BY 'MT2026036';
EXIT;
```
Option B: download the **macOS DMG** from https://dev.mysql.com/downloads/mysql/, install it, choose
*Use Strong Password Encryption* and set the root password to **`MT2026036`**. It adds a MySQL pane in System Settings
to start/stop the server. The client is at `/usr/local/mysql/bin/mysql`.

> Using a different MySQL password? Change `spring.datasource.password` in
> `ESD_Final_Project/src/main/resources/application.properties`.

---

## 2. Create the database (one time, or whenever you want to reset the data)

The scripts must run **in this order**: `create_` → `alter_` → `insert_`.

**Command line (Windows PowerShell and Mac Terminal, same commands):**
```
cd "<path-to>/Placement-Info-main/database"
mysql -u root -p                      # password: MT2026036
```
then inside the `mysql>` prompt:
```sql
CREATE DATABASE IF NOT EXISTS placement_history;
USE placement_history;
SOURCE create_placement_history.sql;
SOURCE alter_placement_history.sql;
SOURCE insert_placement_history.sql;
SELECT COUNT(*) FROM students;        -- should print 30
EXIT;
```

**Or with MySQL Workbench:** connect as root → run `CREATE DATABASE placement_history;` → double-click
`placement_history` in the Schemas panel (makes it the default) → *File → Open SQL Script* → open each of the 3 files in
order and press the ⚡ (Execute) button.

> Running the three scripts again resets everything to the sample data. The `create_` script drops the tables first.

---

## 3. Set up Google OAuth (one time)

You need **two different Google accounts**: one will be the **Admin**, the other the **Normal User**.

1. Open https://console.cloud.google.com → project picker (top bar) → **New project** → name it e.g. `placement-history` → Create, and select it.
2. Left menu → **APIs & Services → OAuth consent screen** (newer console: **Google Auth Platform**) → **Get started**.
   * App name: `Placement History`, user support email: your email → **Audience: External** → contact email → Create.
3. **Audience → Test users → Add users**: add **both** Gmail addresses (Admin and Normal User).
   While the app is in *Testing* mode only these accounts can sign in.
4. **Clients** (or *Credentials → Create credentials → OAuth client ID*):
   * Application type: **Web application**, name: `placement-history-local`
   * **Authorised JavaScript origins:** `http://localhost:3000`
   * **Authorised redirect URIs:** `http://localhost:9191/login/oauth2/code/google`  ← must match exactly
   * Create → copy the **Client ID** and **Client secret**.
5. Create the file `ESD_Final_Project/src/main/resources/application-local.properties` (it is git-ignored,
   so the secret never reaches GitHub) with:
   ```properties
   spring.security.oauth2.client.registration.google.client-id=<paste client id here>
   spring.security.oauth2.client.registration.google.client-secret=<paste client secret here>
   ```
   `application.properties` imports this file automatically. Alternatively set the environment variables
   `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` before starting the backend.
6. The seed data already registers the two demo Google accounts (`hetulmehta20@gmail.com` = Admin,
   `hets0017@gmail.com` = Normal User). To use **your own** Google accounts instead, edit the e-mails in
   `database/insert_placement_history.sql` before running it, or afterwards in MySQL:
   ```sql
   USE placement_history;
   UPDATE employees SET email = 'your.admin.account@gmail.com' WHERE employee_id = 1;   -- ADMIN
   UPDATE employees SET email = 'your.user.account@gmail.com'  WHERE employee_id = 2;   -- USER (Outreach)
   ```
   You can also add or change employees later from the app (**Manage Employees**, Admin only).

> Without step 3–5 the app still works with **email + password** login. Only the Google button will fail.

---

## 4. Run the application

Open **two terminals**.

### Terminal 1 – backend
Windows (PowerShell):
```powershell
cd "<path-to>\Placement-Info-main\ESD_Final_Project"
.\mvnw.cmd spring-boot:run
```
Mac:
```bash
cd "<path-to>/Placement-Info-main/ESD_Final_Project"
chmod +x mvnw            # first time only
./mvnw spring-boot:run
```
Wait for `Started EsdFinalProjectApplication`. The first run downloads Maven and the dependencies, which takes a few minutes.
(IntelliJ alternative: *Open* the `ESD_Final_Project` folder as a Maven project and run `EsdFinalProjectApplication`.)

### Terminal 2 – frontend
Windows (PowerShell) and Mac:
```
cd "<path-to>/Placement-Info-main/ESD_Frontend/placement_frontend"
npm install              # first time only
npm start
```
Open **http://localhost:3000**.

### Logins

| Who | Google login | Email + password login | Role | Can do |
|---|---|---|---|---|
| Admin | `hetulmehta20@gmail.com` (or yours, step 3.6) | `hetulmehta20@gmail.com` / `MT2026036` | ADMIN | Placement history + **Manage Employees** |
| Normal user | `hets0017@gmail.com` (or yours, step 3.6) | `hets0017@gmail.com` / `MT2026036` | USER | Placement history only |
| Not Outreach | — | `accounts.user@example.com` / `MT2026036` | USER (Accounts dept) | **Refused (403)**, used for the exception demo |

(If you changed the e-mails in step 3.6, use the new e-mails for password login too; the password stays `MT2026036`.)

### Run the automated tests (no MySQL needed)
```
cd ESD_Final_Project
.\mvnw.cmd test          # Windows
./mvnw test              # Mac
```
40 API tests run against an in-memory H2 database loaded with the real scripts from `database/`.

---

## 5. Troubleshooting

| Problem | Fix |
|---|---|
| Backend: `Communications link failure` / `Connection refused` | MySQL is not running. Windows: *Services* → start **MySQL84**. Mac: `brew services start mysql@8.4`. |
| Backend: `Access denied for user 'root'@'localhost'` | Wrong MySQL password. Set it to `MT2026036` or change `spring.datasource.password`. |
| Backend: `Unknown database 'placement_history'` / `Table ... doesn't exist` | Do step 2. |
| Backend: `Port 9191 was already in use` | Another backend is still running. Close it (Ctrl + C) or end the `java` process. |
| Frontend: `Port 3000 is already in use` | Close the other app on 3000. The port must stay 3000 for Google and CORS. |
| Windows: `npm : running scripts is disabled on this system` | Run `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned` once in PowerShell, or use `npm.cmd install` / `npm.cmd start`. |
| Mac: `permission denied: ./mvnw` | `chmod +x mvnw` |
| Google: `Error 400: redirect_uri_mismatch` | The redirect URI in Google Console must be exactly `http://localhost:9191/login/oauth2/code/google`. |
| Google: `Access blocked: app has not completed verification` | Add the account under **Audience → Test users** (step 3.3). |
| Login page says *"The Google account … is not registered as an employee"* | Expected for unknown accounts. Add the e-mail in `employees` (step 3.6 or Manage Employees). |
| Page shows *"Cannot reach the server"* | The backend is not running on http://localhost:9191. |
| Windows: `An Application Control policy has blocked this file` during `npm start` | Windows Smart App Control blocked a native build tool. This project uses Vite 7, which works on this laptop. Do not upgrade to Vite 8. |
