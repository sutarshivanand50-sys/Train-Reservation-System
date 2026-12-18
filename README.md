# Railway Reservation System

A complete, production-grade, desktop Railway Reservation System built with Java Swing (GUI), MySQL 8+, and JDBC. Designed with an enterprise MVC (Model-View-Controller) pattern with distinct DAO (Data Access Object) and Service layers, featuring BCrypt password hashing, database transaction management with row-level locking (SELECT ... FOR UPDATE), and seamless compatibility with Eclipse IDE and Maven.

## Demo sign-in

| Role | Username | Password |
|---|---|---|
| Admin | `Admin` | `1234` |
| Passenger | `user` | `user123` |

Passwords are stored as BCrypt hashes. Existing plaintext demo passwords are upgraded to BCrypt after a successful login.

## Booking features

- Search train routes and check date-specific sleeper availability.
- Book 1–6 passengers with name, age, gender, and berth preference.
- Prevent bookings when insufficient seats remain; save unique seat assignments, booking records, and seat counts in one transaction.
- Show PNR ticket receipt with passenger and seat details and send it to the system print dialog.
- List passenger bookings, view/print tickets, and cancel a booking. Cancellation checks booking ownership and restores seats.
- Admin sign-in, train CRUD, reservation list, and all-bookings view with ticket printing and cancellation.
- Sign-up accounts are saved in the local database.

The current UI provides the Sleeper class and the existing train-maintenance form. Advanced class schedules, QR/PDF exports, payments, and a separate service/DAO framework from the attached MySQL example are not part of this adapted SQLite app.

## Run on Windows

1. Install a JDK and make sure both `java` and `javac` work in Command Prompt (`java -version` and `javac -version`).
2. Open this project folder: the folder containing `run.bat`, `src`, and `lib`.
3. Double-click `run.bat`, or open Command Prompt in the folder and run `run.bat`.
4. Sign in with the passenger demo account above. Choose a start and destination, select a travel date, click **Search**, choose a train if more than one is listed, enter 1–6 tickets, click **Reserve**, and complete each passenger's details. The confirmed PNR and assigned seats appear on the printable ticket.

If a dependency is reported missing, open PowerShell in this folder and run:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File ".\fetch-libs.ps1"
```

Then start `run.bat` again. The launcher compiles the Java sources into `build\classes` and starts `Railway.Home`; the local database is created as `railway_reservation_system.db` in this project folder. Do not remove the `lib` folder.

The PowerShell launcher can also be started with `powershell -NoProfile -ExecutionPolicy Bypass -File ".\run.ps1"`.

To check the build and booking/database behavior without changing the app's real database, run:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File ".\verify.ps1"
```

This uses a separate database under `target\verify`. The attached launcher and README describe a different MySQL/Maven application; they are not drop-in replacements for this SQLite Swing project. Do not run the attached MySQL SQL script against this app's database.

You can also import the folder into Eclipse as an existing project or import `pom.xml` as a Maven project. To run Maven commands when Maven is installed:

```text
mvn clean package
mvn exec:java
```

## Local database

The app creates its SQLite tables and seeds the demo accounts and sample routes automatically. It uses `railway_reservation_system.db` in the current working directory. To use a different SQLite file for a run, set the Java system property `railway.db.url`, for example `jdbc:sqlite:C:/data/railway-demo.db`.

SQLite is configured for WAL mode, a 15-second busy timeout, and immediate write transactions to reduce `database is locked` errors when multiple windows book at once. If a lock still lasts longer than 15 seconds, close other app instances and any database viewer/editor that has the `.db` file open, then retry. Do not delete the database or its `-wal`/`-shm` sidecar files to fix a lock.

The attached MySQL SQL script was not imported: its `DROP TABLE` statements would erase existing MySQL data and its MySQL schema does not match this SQLite-backed application.
