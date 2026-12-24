\# FindMyRoom Kigali



Find your perfect house in Kigali.



FindMyRoom Kigali is a Java Swing desktop application that connects \*\*Owners\*\* and \*\*Customers\*\* in Kigali.



Owners post their rooms. Customers search, view, and book them. No more walking around Kigali looking for "Room for Rent" papers.



\## What It Does



\### For Customers

\- Create an account / Login as Customer

\- Search for rooms in Kigali

\- View all available rooms with title, address and price

\- Book a room by entering name and phone

\- Get "Booking Successfully" confirmation



\### For Owners

\- Create an account / Login as Owner

\- Add new rooms to the system

\- View live bookings on the Live Dashboard

\- See who booked, their phone, which room, address, price and time



\## Roles



The app checks the logged-in role in `Findmyroom.java`:



```java

if (Findmyroom.loggedInRole != null \&\& Findmyroom.loggedInRole.equals("Owner"))



Owner = can Add Room + see Live Dashboard

Customer = can Find Room + View Room + Book Room

Technologies Used

Java

Java Swing (JFrame, JTable)

Apache NetBeans IDE 31Maven (pom.xml)JDBC

MySQL Database via DBConnection



**Project Structure**



Findmyroom/

├── pom.xml

├── src/main/java/com/mycompany/findmyroom/

│   ├── controller/

│   │   ├── DBConnection.java   # Database connection - DBConnection.getConnection()

│   │   └── RoomData.java       # Room data handling

│   ├── model/

│   │   └── Booking.java        # Booking model

│   └── view/

│       ├── Findmyroom.java     # Main class, holds loggedInRole

│       ├── welcome.java        # Welcome screen - Find your perfect house in Kigali

│       ├── login.java          # Login screen

│       ├── signup.java         # Signup screen

│       ├── Addroom.java        # Owner: Add a new room

│       ├── Findroom.java       # Customer: Search for a room

│       ├── Viewroom.java       # Customer: View all rooms

│       ├── Bookroom.java       # Customer: Book a room, saves to bookings table

│       └── livedashboard.java  # Owner: Live bookings dashboard

└── README.md





How It Works

1. User signs up / logs in as Owner or Customer
2. Owner goes to Addroom.java to add a room (title, address, price)
3. Customer goes to Findroom.java / Viewroom.java to see rooms
4. Customer goes to Bookroom.java to book. It inserts into bookings table:
* customer\_name
* customer\_phone
* room\_title
* room\_address
* price
* booking\_time

5\. Owner opens livedashboard.java which runs:



&#x20;  SELECT \* FROM bookings ORDER BY booking\_time DESC



And shows it in bookingsTable as: Customer | Phone | Room | Address | Price | Time

**Database**

Connection is handled in:

com.mycompany.findmyroom.controller.DBConnection.java

**Main table: bookings**



|Column             |Description|
|-|-|
|customer\_name|Customer who booked|
|customer\_phone|Customer phone number|
|room\_title| Title of the room|
|room\_address| Location / Address in Kigali|
|price|Room price|
|booking\_time|When the booking was made|







**How to Run**

1. Clone the repository:
"git clone https://github.com/IS-Lab-2026/Java\_projects.git"
2. Open the project in Apache NetBeans IDE 31
3. Create the database and bookings table
4. Update DB URL / username / password in DBConnection.java if needed
5. Right-click project > Run, or run Findmyroom.java
6. Start from welcome.java - "Find your perfect house in Kigali"







**Future Improvements**

1. Add room photos
2. Add filter by price, location, and room type
3. Add payment integration (MoMo)Add SMS / WhatsApp notification to Owner when a Customer books
4. Add rating for Owners

