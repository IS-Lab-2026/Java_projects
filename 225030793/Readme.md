# TransitFare & Commute Log

An offline-first Java Swing desktop application for tracking daily public transit rides, saving reusable routes, selecting stops with an offline map-style picker, and monitoring monthly commute budgets in RWF. It uses **MySQL (via JDBC)** as its primary persistence layer with an automatic **local CSV fallback** (`TransitFareData`), while keeping the original NetBeans GUI Builder `MainFrame.java` untouched as a coursework backup.

## Features

- **Three-Tab Navigation (`ModernCommuteFrame`)**
  - **Home:** Displays monthly spend, rides logged, and remaining budget; supports saved-route selection with auto-filled origin/destination/fare/payment, exact fare entry, one-way/round-trip toggle, payment method selection (`Tap&Go`, `MoMo`, `Cash`), optional notes, and commute logging.
  - **Routes:** Manages saved routes (`From`, `To`, `Fare (RWF)`, `Payment`, `Date`) with add/delete controls and **Map From / Map To** location pickers.
  - **Budget & Insights:** Shows monthly spend, monthly budget target, remaining balance (color-coded for remaining vs. over-budget), and budget updates.
- **Offline Map-Style Location Picker (`LocationPickerDialog`)**
  - Searchable stop/landmark chooser preloaded with common Kigali and Bugesera locations (e.g., *Nyamata (Bugesera)*, *Gikondo*, *Nyabugogo*, *Kicukiro Centre*, *Remera*, *Kimironko*, *CBD / Town*, *Kacyiru*, *Nyanza (Kicukiro)*, *Kanombe / Airport*) while allowing custom typed locations.
- **Repository Abstraction & Dual Persistence**
  - **Primary:** `JdbcCommuteManager` backed by MySQL (`transitfare_db`).
  - **Fallback:** `CsvCommuteManager` storing `routes.csv`, `trips.csv`, and `budget.txt` under `%USERPROFILE%\TransitFareData`.
  - **Compatibility Wrapper:** `CommuteManager` implementing `CommuteRepository`.
- **Preserved Metadata**
  - Retains original route creation dates (`dateAdded`) and payment methods without cluttering dropdown/table labels.

## Project Structure

```text
TransitFareCommuteLog/
├── src/
│   ├── app/
│   │   └── Main.java                  # Entry point (MySQL first, CSV fallback)
│   ├── controller/
│   │   └── CommuteController.java     # UI listeners, validation, summaries, dialogs
│   ├── model/
│   │   ├── CommuteRepository.java     # Persistence interface
│   │   ├── JdbcCommuteManager.java    # MySQL JDBC implementation + schema init
│   │   ├── CsvCommuteManager.java     # Local CSV/text fallback implementation
│   │   ├── CommuteManager.java        # Repository facade/wrapper
│   │   ├── RoutePreset.java           # Saved route model
│   │   └── TripRecord.java            # Logged commute model
│   └── view/
│       ├── ModernCommuteFrame.java    # Primary 3-tab Swing UI
│       ├── LocationPickerDialog.java  # Searchable offline location dialog
│       ├── AddRouteDialog.java        # Auxiliary route dialog
│       └── MainFrame.java             # Untouched NetBeans GUI backup
└── transitfare_schema.sql             # Database & table creation script
## How to Use the Application

### 1. Set Your Monthly Budget
1. Open the **Budget & Insights** tab from the bottom navigation bar.
2. Enter your target monthly commute budget in RWF (e.g., `30000`) and click **Update Budget**.
3. Your **Monthly Budget** and **Remaining Balance** will update immediately here and on the **Home** tab.

### 2. Save Reusable Routes
1. Switch to the **Routes** tab.
2. Enter the **From** and **To** locations manually, or click **Map From** / **Map To** to open the searchable location picker and select a stop (e.g., *Nyamata (Bugesera)*, *Gikondo*, *Nyabugogo*, *Kicukiro Centre*).
3. Enter the one-way **Fare (RWF)** and choose the default payment method (`Tap&Go`, `MoMo`, or `Cash`).
4. Click **Save Route**. The route appears in the table with its creation date and is automatically added to the **Home** dropdown.
5. To remove a route, click its row in the table and press **Delete Selected Route**.

### 3. Log a Commute Ride
1. Go to the **Home** tab.
2. Select a saved route from the **Saved Route** dropdown to auto-fill **From**, **To**, **Price Paid (RWF)**, and the payment method—or type custom values directly.
3. Choose **One Way** or **Round Trip** (selecting *Round Trip* automatically doubles the fare logged).
4. Confirm the payment method (`Tap&Go`, `MoMo`, or `Cash`) and add an optional **Note** (e.g., `morning rush`).
5. Click **Log Commute**. **Spent This Month**, **Rides Logged**, and **Remaining Budget** update right away.

### 4. Monitor Spending & Verify Data
- Check **Budget & Insights** anytime to compare total spending against your monthly target (the remaining balance turns red if you exceed your budget).
- Data is automatically saved to **MySQL** (`transitfare_db`) and persists across restarts. If MySQL is not running when the app launches, a warning dialog appears and the app automatically switches to local CSV storage under `%USERPROFILE%\TransitFareData`.
