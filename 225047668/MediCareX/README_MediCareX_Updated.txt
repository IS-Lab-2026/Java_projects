MEDICAREX UPDATED PROJECT - HANDOFF NOTES

WHAT WAS COMPLETED IN THIS update
1. Dose History page now reads dose_logs and displays medication, scheduled date/time,
   status, and confirmation timestamp.
2. Missed-dose detection records MISSED when a scheduled dose remains unconfirmed
   for 30 minutes after its scheduled time. It runs while MediCareX is open.
3. Stock & Refills page lists each medication, compartment, current stock, threshold,
   and refill status. The user can update stock from the page.
4. Dashboard cards display registered medication count, active schedule count,
   and total missed-dose count.
5. Caregiver monitoring is represented by the Dose History review screen.

DATABASE
1. Open MySQL Workbench.
2. Select/open the medicare_db connection.
3. Run database/medicarex_modules.sql.
4. The existing medications and medication_schedules tables must already match
   the columns used by the existing application.
5. dose_logs requires a unique key on (schedule_id, scheduled_date).

NETBEANS
1. Make a backup of your current MediCareX folder.
2. Open this updated project folder in NetBeans.
3. Confirm pom.xml still points to rw.medicarex.Main.
4. Clean and Build.
5. Run the project.

TEST PLAN
A. Medication: register a test medication with a known stock quantity.
B. Schedule: create an EVERY_DAY schedule one or two minutes ahead.
C. Reminder: wait for the reminder and select YES. Confirm that dose_logs has
   a TAKEN row and the Dose History page displays it.
D. Missed dose: create a second test schedule and select NO when prompted.
   Wait 30 minutes after its scheduled time. Refresh Dose History and confirm
   a MISSED row appears. For a quick classroom demo only, you may temporarily
   change plusMinutes(30) in MedicationReminderService to plusMinutes(1), then
   restore 30 before final submission.
E. Stock: open Stock & Refills, select a medication, update its quantity to a
   value at or below its refill threshold, and confirm REFILL REQUIRED appears.
F. Dashboard: confirm the counts refresh when you revisit/refresh the related
   pages or update medication/schedule data.

IMPORTANT LIMITATIONS
- This is an academic prototype, not a validated medical device.
- Dose confirmation is a patient-reported action, not proof that medication
  was physically dispensed or swallowed.
- Missed-dose scanning only runs while the desktop application is running.
- Stock quantity is manually updated in this software version; it is not yet
  automatically decremented by a physical dispenser.
- Arduino/ESP32, RTC, LCD, keypad, buzzer, LEDs and servo integration remains
  a separate hardware integration stage.
- Before sharing the project publicly, remove local database credentials from
  source code and use environment variables.

ROLE-BASED WORKSPACE UPDATE

The application now opens with a branded MediCareX sign-in screen. The login
selects a role and opens a role-labelled workspace. The shared visual identity
uses a navy/teal medical palette, a consistent MediCareX wordmark, a branded
sign-in panel, workspace identity and sign-out action.

DEMO ACCOUNTS (academic UI demonstration only)
- System administrator: admin / admin123
- Clinician: clinician / clinic123
- Caregiver: caregiver / care123
- Patient: patient / patient123

WORKSPACE NAVIGATION
- System administrator: Overview, Medications, Schedules, Dose history,
  Stock & refills.
- Clinician: Overview, Medications, Schedules, Dose history.
- Caregiver: Overview, Schedules, Dose history, Stock & refills.
- Patient: Overview and Dose history.

SECURITY AND DATA SCOPE NOTICE
The role selection and demo credentials are implemented locally in the desktop
client for classroom demonstration. They are NOT production authentication,
password storage, or a security boundary. The current database schema does not
contain user accounts, role assignments, patient-to-user relationships, or
record-level access rules. Existing medication and dose queries are shared
application-wide. Before real use, implement server/database-backed identity,
hashed passwords, session management, patient ownership checks, audit logging,
and authorization inside the service/DAO layer (not only by hiding navigation).
This remains an academic prototype and is not a validated medical device.
