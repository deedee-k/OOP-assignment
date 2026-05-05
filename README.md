# Vehicle Identification System (JavaFX + PostgreSQL)

A desktop Vehicle Identification System built with **JavaFX** following the
**Model-View-Controller (MVC)** architectural pattern. It connects to
PostgreSQL via JDBC and implements four user modules — Workshop, Customer,
Police, and Insurance — plus an Admin module for user management.

## Tech Stack

- Frontend: **JavaFX 21**
- Backend: **PostgreSQL** (JDBC driver `org.postgresql:postgresql`)
- Build Tool: **Maven**
- Java: **17+**

## Project Structure (MVC)

```
vehicle-id-system/
├── pom.xml
├── schema.sql                 # DB schema + seed data
└── src/main/java/com/vis/
    ├── App.java               # JavaFX entry point
    ├── db/
    │   └── Database.java      # JDBC connection helper
    ├── model/                 # ----- MODEL -----
    │   ├── User.java          # Abstract base class (inheritance root)
    │   ├── AdminUser.java
    │   ├── WorkshopUser.java
    │   ├── CustomerUser.java
    │   ├── PoliceUser.java
    │   ├── InsuranceUser.java
    │   ├── Vehicle.java
    │   ├── Customer.java
    │   ├── ServiceRecord.java
    │   ├── CustomerQuery.java
    │   ├── PoliceReport.java
    │   ├── Violation.java
    │   ├── Insurance.java
    │   └── dao/               # Data Access Objects (JDBC)
    │       ├── UserDao.java
    │       ├── VehicleDao.java
    │       ├── CustomerDao.java
    │       ├── ServiceRecordDao.java
    │       ├── CustomerQueryDao.java
    │       ├── PoliceReportDao.java
    │       ├── ViolationDao.java
    │       └── InsuranceDao.java
    └── controller/            # --- CONTROLLER (FXML controllers) ---
        ├── LoginController.java
        ├── MainController.java
        ├── WorkshopController.java
        ├── CustomerController.java
        ├── PoliceController.java
        ├── InsuranceController.java
        └── AdminController.java

src/main/resources/com/vis/fxml/   # ----- VIEW (FXML) -----
        ├── LoginView.fxml
        ├── MainView.fxml
        ├── WorkshopView.fxml
        ├── CustomerView.fxml
        ├── PoliceView.fxml
        ├── InsuranceView.fxml
        └── AdminView.fxml
```

Each `*.fxml` file declares its UI tree and is bound to its matching
`*Controller` class via the `fx:controller` attribute. Controllers use
`@FXML` field injection for widgets and `onAction="#methodName"` to wire
button clicks — the standard JavaFX FXML pattern.

## Database Setup

1. Create a PostgreSQL database (e.g. `vis`) and run `schema.sql`:
   ```bash
   psql -U postgres -d vis -f schema.sql
   ```
2. Configure the JDBC connection. The app reads from environment variables:
   - `DATABASE_URL` (preferred) — full JDBC URL, e.g.
     `jdbc:postgresql://localhost:5432/vis?user=postgres&password=secret`
   - or `PGHOST`, `PGPORT`, `PGUSER`, `PGPASSWORD`, `PGDATABASE`

## Run

Always launch via the JavaFX Maven plugin — it sets up the JavaFX module
path automatically:

```bash
mvn clean javafx:run
```

> **Note:** This is a **desktop** JavaFX application — it opens a native
> window. It is not viewable inside a browser. Run it on your local machine.

### Troubleshooting: *"JavaFX runtime components are missing"*

If you see this error, it means the app was launched with plain `java`
(or from an IDE) without the JavaFX modules on the module path.

Solutions, in order of preference:

1. **Use Maven**: `mvn clean javafx:run` — this just works.
2. **In IntelliJ / Eclipse**, run the class **`com.vis.Launcher`** (not
   `com.vis.App`). `Launcher` does not extend `Application`, so the JVM
   does not perform the JavaFX runtime check at startup, and JavaFX
   classes are loaded from the classpath dependencies.
3. **From the command line with a manual download** of the JavaFX SDK:
   ```bash
   java --module-path /path/to/javafx-sdk-21/lib \
        --add-modules javafx.controls,javafx.fxml \
        -cp target/classes:<deps>  com.vis.Launcher
   ```

## Default Logins (seeded)

| User ID    | Password | Role      |
|------------|----------|-----------|
| admin      | admin    | ADMIN     |
| workshop1  | pass     | WORKSHOP  |
| customer1  | pass     | CUSTOMER  |
| police1    | pass     | POLICE    |
| insurance1 | pass     | INSURANCE |

## Key Features (mapped to rubric)

- **Menu Bar & Menu Items** — `File > Exit`, `Help > About` in `MainView`.
- **TableView** — every module displays its records in a `TableView`.
- **Pagination & ScrollPane** — `CustomerView` shows a `ScrollPane` with 20+
  items and a `Pagination` control flips between pages of records.
- **Progress Indicators** — `ProgressBar` and `ProgressIndicator` shown on the
  dashboard while data loads.
- **Visual Effects** — `DropShadow` on the main action button; a
  `FadeTransition` continuously fades the login button in and out.
- **PostgreSQL via JDBC** — all DAO classes use `java.sql` + the PostgreSQL
  driver.
- **Exception Handling** — every JDBC call is wrapped in `try/catch`
  (`SQLException`) and surfaced through alert dialogs.
- **Inheritance & Polymorphism** — abstract `User` base class is extended by
  `AdminUser`, `WorkshopUser`, `CustomerUser`, `PoliceUser`, `InsuranceUser`,
  each overriding `dashboardTitle()` and `openDashboard()`.
- **MVC** — strict separation between `model/`, `view/`, and `controller/`.

## GitHub

Initialize and push:

```bash
git init
git add .
git commit -m "Initial commit: Vehicle Identification System"
git branch -M main
git remote add origin https://github.com/<your-username>/vehicle-id-system.git
git push -u origin main
```

Then add your repository link to your submission documentation.
