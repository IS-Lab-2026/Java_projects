PLANOVA – Event Planning and Management System

1. About the Project

Planova is a Java desktop application designed to help event organizers plan and manage events easily. It keeps all important information in one place.

2. Problem Statement

Managing events using notebooks and separate documents can be difficult. Information can get lost, dates can be confused, and expenses can be poorly managed.

Planova helps solve this problem by keeping everything organized in one system.

3. Main Features

- Client Management: Add, edit, view and search for clients.
- Event Management: Create and manage events.
- Venue Management: Store venue names, locations and capacity.
- Schedule Management: Record event activities and their times.
- Budget Tracking: Record estimated costs and expenses.
- Search and Reports: Find event information and view simple reports.

4. Users

- Administrator: Manages system records and user access.
- Event Organizer: Manages clients, events, venues, schedules and budgets.

5. Technologies Used

- Java
- Java Swing
- SQLite or MySQL
6. Database and MVC Architecture

Planova uses SQLite to store and manage information such as clients, events, venues and budgets.

I connected the Java application to the database using JDBC through a database connection class called "DBConnection".

I used the MVC (Model-View-Controller) architecture to organize the project:

- Model: Handles data and database operations.
- View: Displays the user interface using Java Swing.
- Controller: Connects the Model and View and handles user actions.

This structure makes the project easier to organize, understand and maintain.

7. How It Works

1. The user logs into the system.
2. The user adds or selects a client.
3. The user creates an event.
4. The user adds venue, schedule and budget information.
5. The system saves the information for future use.

8. Expected Benefits

- Keeps information organized.
- Saves time when managing events.
- Makes it easier to track expenses.
- Reduces mistakes and lost information.

9. Future Improvements

Future versions may include:

- Online payments.
- Automatic invitations.
- SMS notifications.
- Online venue booking.

10. Conclusion

Planova provides a simple way to manage events in one place. It helps event organizers save time, stay organized and manage their work more efficiently.
