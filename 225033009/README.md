Tailoring Management System

Java Swing Desktop Application

1. Project Description

Tailoring Management System is a desktop application developed to help tailoring businesses manage customers, measurements, orders, payments, and production activities in one system.

The application provides a centralized way to organize tailoring operations and track customer orders from registration to delivery.

2. Technologies Used

* Java 17
* Java Swing
* Apache Maven
* MySQL / MariaDB
* JDBC
* NetBeans IDE 25

3. Main Features

* Customer Management: Register and manage customer information.
* Measurement Management: Record and manage customer measurements.
* Order Management: Create and track tailoring orders.
* Payment Management: Record payments and monitor outstanding balances.
* Production Management: Track order progress through production stages.
* Reports: Generate reports showing order values and payment information.
* User Authentication: Login system with administrator and staff roles.

4. Production Workflow

Orders can progress through the following stages:

Pending → Cutting → Sewing → Finishing → Ready → Delivered.

Unpaid pending orders may also be cancelled.

5. System Architecture

The application follows the Model-View-Controller (MVC) architectural approach.

* Model: Handles application data and business objects.
* View: Provides the graphical user interface using Java Swing forms.
* Controller: Handles application actions and communication between the interface and data operations.
* DAO: Manages database operations.

6. Database

The application uses a MySQL database named tailoring_management.

The database backup is available in:

database/tailoring_management.sql

The database contains seven main tables:

1. Customers
2. Measurements
3. Orders
4. Order Measurements
5. Payments
6. Production History
7. Users

7. Installation and Setup

1. Install JDK 17, Maven, NetBeans IDE, and MySQL or MariaDB.
2. Download or clone this repository.
3. Import database/tailoring_management.sql into your database server.
4. Configure the database connection and create the required database user with appropriate permissions.
5. Set the TAILORING_DB_PASSWORD environment variable to the database user’s password.
6. Open the project in NetBeans.
7. Select Clean and Build.
8. Open AuthDAO.java and run the file using Shift + F6 to create the initial administrator account if the users table is empty.
9. Run the main project and log in.

The initial administrator account uses the username admin. Choose a private password of at least 10 characters during setup.

8. Project Structure

TailoringManagement/
│
├── database/
│   └── tailoring_management.sql
│
├── src/
│   └── main/
│       └── java/
│           └── com/mycompany/tailoringmanagement/
│
├── pom.xml
├── README.md
└── README_FIRST.md

9. Conclusion

The Tailoring Management System provides a computerized solution for managing daily tailoring activities. It brings customer records, measurements, orders, payments, and production tracking together in one application, helping improve organization and business operations.

Project: Tailoring Management System
Platform: Java Swing Desktop Application
