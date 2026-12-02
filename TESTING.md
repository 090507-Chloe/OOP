# MediCord — Test Plan

Environment: Eclipse, MySQL 8.x, fresh run of `schema.sql`. Fill the **Actual** and **Pass/Fail** columns while testing.

## A. Test cases

| ID | Module | Steps | Expected | Actual | Pass/Fail |
|---|---|---|---|---|---|
| TC-01 | Login | Role Admin, `admin` / `admin123`, click Log in | Admin dashboard opens (Overview page) | | |
| TC-02 | Login | Role Doctor, `doctor` / `wrongpass` | Red text: “Invalid username or password for the Doctor role.”; password cleared | | |
| TC-03 | Login | Leave username and password empty, click Log in | “Please enter your username and password.” | | |
| TC-04 | Login | Role Admin but credentials `doctor` / `doctor123` | “Invalid username or password for the Admin role.” | | |
| TC-05 | Login | Archive `mvillanue`/`lgarcia` (SQL), then log in as that user | Rejected with the invalid-credentials text | | |
| TC-06 | Admin › Staff Accounts | Open page | 5 rows from MySQL; columns Full name, Username, Role, Status | | |
| TC-07 | Admin › Add user | “+ Add user”, name `Test Nurse`, username `tnurse`, role Receptionist, OK | New row appears at bottom, Status Active; row exists in `users` | | |
| TC-08 | Admin › Add user | Leave name blank, OK | “Name and username are required.” | | |
| TC-09 | Admin › Add user | Username `a b`, OK | Validation message about 3–30 letters/digits/underscores; no row added | | |
| TC-10 | Admin › Add user | Reuse username `admin` | “That username is already taken.” | | |
| TC-11 | Admin › Archive | Call `archiveUser("tnurse")`, confirm | Row Status shows “Archived”; `is_archived = 1`; row not removed | | |
| TC-12 | Admin › Search | Type `doctor` in search | Table filters live | | |
| TC-13 | Receptionist › Patients | Open page | Patients loaded from MySQL (P-1021…P-1025) | | |
| TC-14 | Receptionist › Register | Name `Test Patient`, contact `0917 111 2222`, Save | Popup “Patient registered with ID P-1026.”; Patients page shows new row | | |
| TC-15 | Receptionist › Register | Leave contact blank, Save | “Name and contact number are required.” | | |
| TC-16 | Receptionist › Register | Contact `abc`, Save | Message “Contact number format is invalid.”; nothing saved | | |
| TC-17 | Receptionist › Register | Pick a future date of birth, Save | “Date of birth cannot be in the future.” | | |
| TC-18 | Receptionist › Appointments | Open page | Today's appointments with Time, Patient, Doctor, Reason, Status | | |
| TC-19 | Doctor › Today's Queue | Open page | Queue shows all of today's visits except “Done” | | |
| TC-20 | Doctor › Consultation | Select patient, empty diagnosis, Save | “Please enter a diagnosis or notes.” | | |
| TC-21 | Doctor › Consultation | Diagnosis `Flu`, blank prescription, Save | “Consultation saved.”; Patient Records shows the new row on top with prescription `None` | | |
| TC-22 | Doctor › Patient Records | Search `Pedro` | Only matching rows remain | | |
| TC-23 | Startup | Stop MySQL, run `Main` | One error dialog, app exits (no console-only crash) | | |
| TC-24 | Persistence | Register a patient, close app, run again | Patient still listed | | |
| TC-25 | UI regression | Compare each page with the original app | Layout, colors, fonts, labels identical (except noted data differences) | | |

## B. End-to-end scenario

1. Run `schema.sql`; start `Main`. Log in as **admin**; add user `tnurse` (Receptionist). Check the Status column.
2. Log out. Log in as **reception**; register patient “Test Patient”; note the new ID; open Patients and Appointments.
3. Log out. Log in as **doctor**; open Today's Queue; open Consultation, save a diagnosis for a queued patient.
4. Confirm the record is on top of Patient Records and in MySQL: `SELECT * FROM consultations ORDER BY id DESC;`.
5. Log in as admin again; archive `tnurse` via `archiveUser`; confirm the row shows “Archived”.
6. Try to log in as `tnurse` (default password `medicord123`) → rejected with the invalid-credentials text.
7. Stop MySQL and restart the app → single error dialog, app exits.

## C. Screenshot placeholders

- [ ] SS-01 Login screen
- [ ] SS-02 Login error (wrong password)
- [ ] SS-03 Admin Overview
- [ ] SS-04 Admin Staff Accounts (initial)
- [ ] SS-05 Add user dialog
- [ ] SS-06 Staff Accounts with new user
- [ ] SS-07 Staff Accounts with “Archived” status
- [ ] SS-08 Receptionist Register Patient (filled)
- [ ] SS-09 Receptionist Patients (new ID visible)
- [ ] SS-10 Receptionist Appointments
- [ ] SS-11 Doctor Today's Queue
- [ ] SS-12 Doctor Consultation form
- [ ] SS-13 Doctor Patient Records (new row on top)
- [ ] SS-14 MySQL Workbench `users` table with `is_archived`
- [ ] SS-15 DB-down error dialog
