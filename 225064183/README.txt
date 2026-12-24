SIMS - Smart Inventory Management System
University of Rwanda - Reg. No. 225064183

HOW TO OPEN IN NETBEANS
1. Unzip SIMS.zip.
2. NetBeans: File > Open Project... > choose the "SIMS" folder (it shows a coffee-cup icon) > Open Project.
3. Press F6 (Run). Main class: sims.Main

LOGIN (created the first time the program runs)
  Owner : owner  / owner123   (can do everything, including removing goods)
  Worker: worker / worker123  (cannot remove goods)

WHERE IS THE DATABASE?
A folder called "data" is created inside the project folder. All goods, users and sales
are saved there every time something changes, so nothing is lost when the computer is switched off.
Delete the "data" folder to start again from empty.

FEATURES
1. Login            - LoginFrame
2. Products         - add, change, remove, find (Products tab)
3. Stock in / out   - deliveries and sales (Stock In / Out tab)
4. Low-stock alerts - items at or below their "warn at" level (Alerts tab)
5. Expiry alerts    - expired or expiring within 14 days (Alerts tab)
6. Reports          - current stock and daily sales (Reports tab)
The Dashboard tab shows total goods, items running low and items about to expire.

PACKAGES
sims.model    - Product, User, Role, StockMovement
sims.data     - Database (saves and loads the data files)
sims.service  - InventoryService (all the shop rules)
sims.ui       - Swing screens
