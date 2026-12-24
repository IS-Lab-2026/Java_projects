Campus Lost and Found Matching System

This is a Java desktop application I created to help manage lost and found items around campus. Instead of writing reports in paper notebooks, users can record lost or found items, search through them, pair a lost item with a found item, and update the status once an item is returned. All records are stored in a local MySQL database so nothing gets lost when the program is closed.

Project Classes


1. Item.java

This is the abstract parent class for all items in the system. It stores the shared details that both lost and found items have so I did not need to write the same fields twice.

• Variables: id, name, category, description (contact details), location, date, and status.

• Methods:
	• Getters (getId(), getName(), getCategory(), getDescription(), getLocation(), getDate(), getStatus()) to access the item details.
	
	• setStatus() to change an item's status to Matched or Returned.
	
	• getType() as an abstract method that the child classes override.
	
	• toString() to format how each item appears in the lists on screen.

2. LostItem.java

This class extends Item and represents an item that someone lost on campus.
• Methods:

	• Its constructor passes the item details to the Item parent class using super(...).
	• getType() returns "LOST".

3. FoundItem.java

This class also extends Item and represents an item that someone found and reported.
• Methods:

	• Its constructor passes the item details to Item using super(...).
	
	• getType() returns "FOUND".

4. MainFrame.java

This class builds the user interface using Java Swing. It handles the layout, text fields, lists, and buttons without mixing in database code.

• Screen Layout:

	• A form on the left for entering item details (Lost or Found, name, category, location, date, and contact info) along with Submit Report and Clear Form buttons.

	• A Search bar at the top to filter items by keyword.
	
	• Two side-by-side lists in the center showing Lost Items on the left and Found Items on the right.
	
	• Three action buttons at the bottom: Match Selected Items, Mark as Returned, and Clear All Items.
	
• Methods: Helper methods to read input fields, clear the form, show popup alerts (JOptionPane), and attach button listeners.

5. DatabaseHelper.java

This class connects the Java application to the campus_lost_found MySQL database using JDBC.
• Methods:

	• connect() opens the database connection on localhost:3306.
	
	• saveItem() runs an INSERT query to store a new lost or found report in the items table.
	
	• getItems() runs SELECT * FROM items at startup so existing records load back into the lists.
	
	• changeStatus() runs an UPDATE query when an item is marked as Matched or Returned.
	
	• deleteAll() runs DELETE FROM items when the user clears all records.

6. Main.java

This is the entry point of the application (main method) that connects MainFrame, the item classes, and DatabaseHelper.
• Methods:

	• main() initializes the window, loads saved records from MySQL, and connects the button events.
	
	• submitItem() checks that required fields are filled, creates a LostItem (L- ID) or FoundItem (F- ID), saves it to MySQL, and refreshes the lists.
	
	• searchItems() filters both lists using the keyword entered in the search bar.
	
	• matchItems() pairs one selected lost item with one selected found item and updates both statuses to Matched.
	
	• markReturned() updates the selected item's status to Returned in both the interface and the database.
	
	• clearAll() asks for confirmation before clearing all items from the lists and MySQL.
	
	• updateLists() refreshes the Lost and Found lists on screen whenever items are added, searched, or updated.
	
	How to Run the Application

1. Open XAMPP and start Apache and MySQL.
   
3. Open phpMyAdmin, create a database named campus_lost_found, and import the campus_lost_found.sql file.

   
5. Open the project in Apache NetBeans (make sure mysql-connector-j is in Dependencies) and run Main.java.
