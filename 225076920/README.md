# CampusConnect

## 1. Project Overview

CampusConnect is a Java Swing desktop application designed to help
university students discover activities and events taking place on
campus.

Event organizers create accounts, publish campus events, and share event
information. Students can browse published events, view event details,
and indicate whether they plan to attend. The system also supports
campus venue browsing and venue booking workflows.

## 2. Main Objectives

-   Make campus event information easier for students to find.
-   Allow authorized organizers to publish and manage events.
-   Let students view event descriptions, dates, times, venues, and
    event images.
-   Allow students to register their intention to attend an event.
-   Help organizers review attendance information.
-   Provide a way to browse campus venues and submit venue booking
    requests.

## 3. Users of the System

### Event Organizers

-   Create an organizer account.
-   Log in to the application.
-   Publish campus events.
-   Provide event details such as title, description, category, date,
    start time, end time, venue, and image.
-   Review student attendance records.
-   View venue booking requests associated with their activities, where
    available in the installed version.

### Students

-   Browse campus events without creating an organizer account.
-   Search for events and open an event to see its details.
-   Mark that they will attend an event.
-   Browse available campus venues and submit a booking request, where
    that feature is enabled.

### Administrator

Some project versions include administrator screens for managing system
information and reviewing venue booking requests. Use the administrator
functions only if they are included in the version you have installed.

## 4. Main Features

-   **Home screen:** Provides navigation to the main areas of the
    application.
-   **Organizer registration and login:** Organizers create accounts and
    sign in to publish events.
-   **Event publishing:** Organizers enter event information and may
    attach an image.
-   **Browse events:** Students can view published campus events.
-   **Event details:** Displays information about a selected event,
    including its description, category, date, time, venue, and image
    when available.
-   **Attendance registration:** Students can indicate that they will
    attend an event.
-   **Attendance management:** Organizers can review registered students
    and attendance totals.
-   **CSV export:** Attendance information can be exported to a CSV file
    if the export function is included in the installed version.
-   **Venue browsing and booking:** Users can view campus venues and
    submit booking requests if the venue module is included.

## 5. Technologies Used

  -----------------------------------------------------------------------
  Technology                          Purpose
  ----------------------------------- -----------------------------------
  Java (JDK 21)                       Main programming language and
                                      application logic

  Java Swing                          Builds the desktop graphical user
                                      interface

  Java AWT                            Handles layouts, colors, fonts, and
                                      GUI events

  JFrame                              Creates application windows

  JPanel                              Organizes interface components

  JButton                             Provides clickable actions

  JLabel                              Displays labels and information

  JTextField                          Accepts text input

  JPasswordField                      Accepts password input

  JTable                              Displays event, attendance, or
                                      booking records

  JOptionPane                         Displays messages, confirmations,
                                      and errors

  SQLite                              Stores application data locally

  SQLite JDBC Driver                  Connects Java code to the SQLite
                                      database

  JDBC                                Executes database queries and
                                      updates

  Try-Catch                           Handles exceptions and helps
                                      prevent unexpected application
                                      crashes
  -----------------------------------------------------------------------

## 6. Requirements

Before running the project, make sure you have:

-   Windows 11 (or another operating system that supports Java).
-   Java Development Kit (JDK) 21 installed.
-   Visual Studio Code installed.
-   The Java extensions for Visual Studio Code.
-   The SQLite JDBC driver JAR file in the project's `lib` folder.

## 7. Project Folder Structure

The project should be arranged approximately as follows. The exact Java
file list may differ depending on the version you are using.

``` text
campusconnect/
│
├── lib/
│   └── sqlite-jdbc-3.55.0.0.jar
│
├── src/
│   ├── Main.java
│   ├── Database.java
│   ├── Event.java
│   ├── HomeGUI.java
│   ├── LoginGUI.java
│   ├── RegisterGUI.java
│   ├── OrganizerDashboardGUI.java
│   ├── CreateEventGUI.java
│   ├── BrowseEventsGUI.java
│   ├── EventDetailsGUI.java
│   └── ... other project classes
│
└── campusconnect.db
```

The database file may be created automatically when the application
starts. Keep the JDBC JAR file in the location expected by the compile
and run commands below.

## 8. How to Set Up and Run the Project in VS Code

### Step 1: Open the project

1.  Extract the CampusConnect project folder if it is in a ZIP archive.
2.  Open Visual Studio Code.
3.  Select **File → Open Folder**.
4.  Choose the `campusconnect` folder.

### Step 2: Check Java

Open the VS Code terminal and run:

``` powershell
java -version
javac -version
```

Both commands should display an installed Java version. The project is
intended to use JDK 21.

### Step 3: Check the SQLite JDBC driver

Confirm that this file exists:

``` text
lib/sqlite-jdbc-3.55.0.0.jar
```

If your JAR file has a different name or version, update the classpath
in the commands below to match its actual name.

### Step 4: Compile the Java files

In the VS Code terminal, run:

``` powershell
cd src
javac -cp ".;..\lib\sqlite-jdbc-3.55.0.0.jar" *.java
```

If compilation succeeds, the terminal should return to the prompt
without Java compilation errors.

### Step 5: Run CampusConnect

Run:

``` powershell
java -cp ".;..\lib\sqlite-jdbc-3.55.0.0.jar" Main
```

The CampusConnect home window should open.

## 9. How to Use the Application

### For an event organizer

1.  Open CampusConnect.
2.  Select the organizer login or registration option.
3.  Create an organizer account if you do not already have one.
4.  Log in.
5.  Open the organizer dashboard.
6.  Select **Create New Event**.
7.  Enter the event details and choose an image if required.
8.  Publish the event.
9.  Use the attendance management screen to review student
    registrations.

### For a student

1.  Open CampusConnect.
2.  Select **Browse Events**.
3.  Search for or select an event.
4.  Open the event details.
5.  Review the event description, date, time, and venue.
6.  Use the attendance option to indicate that you will attend, entering
    the requested student information.

Students do not need an organizer account to browse events. Organizer
registration is intended for people who publish events.

### For venue booking

If venue booking is available in your version:

1.  Open the campus venue section.
2.  Browse the available venues.
3.  Select a venue and provide the requested booking details.
4.  Submit the request.
5.  Check the booking status in the relevant booking screen.

## 10. Database Information

CampusConnect uses SQLite to store application information locally.
Depending on the modules in your version, the database can contain
organizer accounts, events, student attendance records, venues, and
booking requests.

The application initializes its database tables through the database
initialization code when it starts.

### Resetting the database

To start with an empty database:

1.  Close every CampusConnect window.
2.  Stop the Java application in VS Code.
3.  Make a backup of `campusconnect.db` if you may need the existing
    records.
4.  Delete the database file from the location configured in
    `Database.java`.
5.  Run CampusConnect again. The database initialization method should
    create a fresh database and its tables.

**Warning:** Deleting the database permanently removes the records
stored in that file, including accounts and events. You will need to
register accounts and enter data again. Make sure you identify the
correct database file before deleting it.

## 11. Troubleshooting

### `java` or `javac` is not recognized

-   Confirm that JDK 21 is installed.
-   Check that the JDK `bin` directory is included in the Windows
    `PATH`.
-   Close and reopen VS Code after changing environment variables.
-   Run `java -version` and `javac -version` again.

### `No suitable driver found`

-   Confirm that the SQLite JDBC JAR exists in the `lib` folder.
-   Check that the JAR filename in the classpath matches the actual
    filename.
-   Include the JAR in both the compile and run commands.

### Database connection fails

-   Check the database URL in `Database.java`.
-   Confirm that the database path is correct for the folder from which
    the application is launched.
-   Make sure the application has permission to create or write to the
    database file.

### A screen or class cannot be found

-   Make sure you opened the main `campusconnect` folder, not only the
    `src` folder.
-   Compile all Java files using the command in Step 4.
-   Read the first compiler error and correct it before running the
    application.

## 12. Limitations and Future Improvements

Possible future improvements include:

-   Sending automatic notifications when new events are published.
-   Supporting multiple computers through a shared online database.
-   Adding email notifications and reminders.
-   Improving student identity verification.
-   Adding event capacity limits and waitlists.
-   Improving venue availability checks to prevent conflicting bookings.
-   Adding stronger account security and password recovery.

These are suggested future improvements and should not be considered
implemented unless they are present in the submitted application.

## 13. Conclusion

CampusConnect is a Java Swing desktop application that brings campus
event information and related activities into one system. It provides
organizers with tools to publish events and review attendance, while
students can discover events, read their details, and indicate their
intention to attend. The project demonstrates Java programming,
object-oriented design, graphical user interface development, JDBC
connectivity, and SQLite database management.
