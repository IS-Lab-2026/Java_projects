PROJECT CONNECT WITH US 
Connect With Us is a Java desktop app  where people register and log in as a Student or an Organizer
Organizers post campus events, 
Everyone can browse events on their own campus or on other campuses and RSVP

Windows (what the user sees)

App.java :the starting point and it creates the database,after opens the welcome window
conect_with_us.java :the welcome window with the LOGIN and REGISTER buttons
login.java: checks email and password and opens the Dashboard
REGISTER.java: creates a new account (name, email, campus, role, password)
Dashboard.java: the main window with the events table,filter,search,RSVP,logout,and organizer-only buttons
AddEvent.java: the form where an organizer saves a new event

Data classes (what a thing is)

User.java: the base class with id,name,email,and campus and it is abstract and demands a getRole()
Student.java and Organizer.java: extend User and return "STUDENT" or "ORGANIZER",and the Dashboard uses this to show or hide organizer buttons
Campus.java: one campus (id, name, location)
Event.java: one event (title, description, date, location, category, campus, organizer)

Database classes (how data is saved and read)

UserDAO.java: registers users, finds them by email, and checks a login
CampusDAO.java: loads the list of campuses
EventDAO.java: adds, searches, lists, and deletes events
RsvpDAO.java: adds and cancels RSVPs, lists a person's RSVPs, and counts attendees
PasswordUtil.java: turns a password into a SHA-256 hash, so the real password is never stored

The database (connectwithus)

campuses: the list of campuses
users: accounts, with the password hash and role
events: all posted events
rsvps: which user joined which event

Programming ideas it shows

Inheritance (Student and Organizer extend User
DAO pattern (one class per table for the SQL)
JDBC with PreparedStatement, which protects against SQL injection
Password hashing, Swing windows, input checks, and error messages
