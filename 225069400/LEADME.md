     Campus Lost and Found Matching System

This is my Java desktop project for managing lost and found items on campus. Users can record lost or found items, search for them, match a lost item with a found item, and mark items as returned. Everything is saved in a MySQL database so the data stays there even after closing the app.

What Each Class Does


1. Item.java

This is the main parent class (abstract) for all items in the system. It holds the common details that both lost and found items share so I didn't have to repeat the same code twice.

• Variables: id, name, category, description (contact info), location, date, and status.

• Functions:

	• Getters (getId(), getName(), getCategory(), getDescription(), getLocation(), getDate(), getStatus()) to read item information.
	
	• setStatus() to change the status when an item is matched or returned.
	
	• getType() which is an abstract method implemented by the child classes.
	
	• toString() to format how each item line looks inside the lists on screen.

2. LostItem.java

This class extends Item and represents an item that someone lost.

• Functions:

	• Its constructor sends the item details to the Item parent class using super(...).
	
	• getType() returns "LOST".

3. FoundItem.java

This class also extends Item and represents an item that someone found on campus.

• Functions:

	• Its constructor sends the details to Item using super(...).
	
	• getType() returns "FOUND".

4. MainFrame.java

This class creates the graphical window (GUI) using Java Swing. It only handles the screen design and buttons, not the database logic.

• What is on the screen:

	• A form on the left to enter item details (Lost or Found, name, category, location, date, contact info) with Submit Report and Clear Form buttons.
	
	• A Search bar at the top to filter items.
	
	• Two lists in the middle showing Lost Items on the left and Found Items on the right.
	
	• Three buttons at the bottom: Match Selected Items, Mark as Returned, and Clear All Items.
	
• Functions: Methods to read text from the input boxes, clear the form, show popup messages (JOptionPane), and attach listeners to the buttons.

5. DatabaseHelper.java

This class connects the Java app to the campus_lost_found MySQL database using JDBC.
• Functions:
	• connect() opens the connection to MySQL on localhost:3306.
	
	• saveItem() runs an INSERT query to save a new lost or found item into the items table.
	
	• getItems() runs SELECT * FROM items when the app opens to load all saved records back into the lists.
	
	• changeStatus() runs an UPDATE query when an item is marked as Matched or Returned.
	
	• deleteAll() runs DELETE FROM items when the user clicks Clear All Items.

6. Main.java

This is the starting class (main method) that connects the screen (MainFrame), the item objects, and the database (DatabaseHelper) together.

• Functions:
	• main() opens the window, loads saved items from MySQL, and sets up the button actions.
	
	• submitItem() checks that required fields are filled, creates a LostItem (with L- ID) or FoundItem (with F- ID), saves it to MySQL, and updates the screen.
	
	• searchItems() filters both lists based on what is typed in the search box.
	
	• matchItems() links one selected lost item and one selected found item and sets both statuses to Matched.
	
	• markReturned() changes the selected item's status to Returned in both the app and the database.
	
	• clearAll() deletes all items after asking for confirmation.
	
	• updateLists() refreshes the Lost and Found lists on screen whenever changes happen.
	
