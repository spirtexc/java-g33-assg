# G33_assg — Self Defence Academy Management System (SDAMS)

CT038-3-2-OODJ group assignment. A Java Swing desktop app with role-based dashboards, storing its data as JSON files read and written with Jackson.

## Roles and test accounts

Every test account's password is the same as its username.

| Role | Username | Opens | Main features |
| --- | --- | --- | --- |
| Administrator | `admin`, `admin2` | `AdminMenu` | Manage staff and student accounts, view payments |
| Manager | `manager` | `Manager` | Manage administrators, staff report, monthly/yearly revenue report |
| Instructor | `instructor`, `inst_aisha`, `inst_marcus` | `InstructorMenu` | Manage own classes, report facility problems, view ratings |
| Facilities Officer | `facilities` | `FacilitiesOfficerMenu` | Handle facility problems, manage equipment units |
| Attendance Officer | `attendance` | `AttendanceFrame` | Record and update attendance, attendance reports |
| Student | `student`, `stu_arif`, `stu_chloe`, `stu_ravi` | `StudentMain` | Book classes, pay or refund, rate instructors |

`stu_jason` and `inst_old` are inactive accounts and are refused at login.

## Requirements

- JDK 17 or newer
- Jackson 2.16.1 (`jackson-core`, `jackson-databind`, `jackson-annotations`), already in `lib/`

## Running

Always start from `g33_assg.G33_assg`. It restores the data files, then opens the login screen, which opens the dashboard for the user's role.

- **VS Code**: open the repository folder, install the recommended extensions when prompted, then press **F5**.
- **NetBeans**: *File → Open Project* → select this folder → **Run Project (F6)**.

Running a single screen on its own (NetBeans *Run File*, Shift+F6) skips the login and the data restore; use it only for quick layout checks.

## Data

| Folder | Purpose | In Git |
| --- | --- | --- |
| `src/data/` | Seed data: a complete, linked test set for every role | Yes |
| `data/` | Working data the app reads and writes at runtime | No (`.gitignore`) |

On every start, `Restore.restore()` copies `src/data/*.json` over `data/`, so each run begins from the same test data and changes made while running are discarded. Switch to `Restore.restoreMissing()` in `G33_assg.java` to keep changes between runs.

| File | Contents | Linked to |
| --- | --- | --- |
| `user.json` | All accounts (SHA-256 + Base64 password hashes) | — |
| `classes.json` | Class schedule | instructor → `user.json` |
| `bookings.json` | Class bookings | student → `user.json`, class → `classes.json` |
| `payments.json` | One payment per booking | booking → `bookings.json` |
| `attendance.json` | Attendance per booking | booking → `bookings.json` |
| `ratings.json` | Ratings per attended class | attendance → `attendance.json` |
| `facility_problem.json` | Facility issues | instructor → `user.json` |
| `equipment.json` | Equipment units | — |

To change test data, edit `src/data/` and keep every ID reference valid. File names are lowercase; do not add files whose names differ only by case, because Windows treats them as the same file.

## Project structure

| Area | Files |
| --- | --- |
| Entry point and login | `G33_assg`, `login`, `Restore` |
| Shared | `Users`, `Utility` |
| Manager | `Manager`, `Booking`, `Payment` |
| Instructor | `InstructorMenu`, `ClassSchedule`, `FacilityProblem`, `Rating`, `Attendance` |
| Attendance Officer | `AttendanceFrame`, `AttendanceService`, `AttendanceRecord`, `AttendanceSearch` |
| Student | `StudentForms/` (`StudentMain`, `StudentBookClass`, `StudentPayment`, `StudentInstructorRating`, `LoadTables`), `AdminPayment` |
| Administrator and Facilities Officer | `AdminMenu`, `FacilitiesOfficerMenu`, `Equipment` |

Screens with a `.form` file are edited in the NetBeans GUI designer. `AttendanceFrame` and `StudentMain` are written in code and have no `.form`.

## Git workflow

| Branch | Module |
| --- | --- |
| `main` | Merged, working version. Changes arrive through pull requests. |
| `manager` | Manager |
| `instructor` | Instructor |
| `student` | Student |
| `attendance` | Attendance Officer |
| `admin-facilities` | Administrator and Facilities Officer |

1. Work only on your own branch, never directly on `main`.
2. Before starting new work, merge the latest `main` into your branch (VS Code: *Source Control → … → Branch → Merge → origin/main*), run the app, then **Sync**.
3. Commit only the files you meant to change (`git add <file>`), with a message that says what changed.
4. Open a pull request into `main`: *base: main ← compare: your branch*.

Rules that prevent most merge conflicts:

- Announce changes to shared files first: `login.java`, `Users.java`, `Utility.java`, `G33_assg.java` and anything in `src/data/`.
- Do not edit other people's screens. Opening a `.form` in the NetBeans designer can rewrite it even without changes; read other screens in Source view or in VS Code.
- Do not commit `nbproject/build-impl.xml` or `nbproject/genfiles.properties` when NetBeans regenerates them; restore them with `git restore <file>`.
