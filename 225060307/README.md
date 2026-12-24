# Smart Local Market Price Tracker

**Registration Number:** 225060307  
**Course:** Java Programming  
**Application Type:** Offline Java Desktop Application (Java Swing + SQLite)

## Overview
The **Smart Local Market Price Tracker** is a desktop system that records, compares, and analyzes everyday food prices across local markets in Kigali (such as Kimironko, Nyabugogo, Nyarugenge, and Kicukiro) in Rwandan Francs (**RWF**). It works completely offline using a local SQLite database.

## Features

### Authentication
- Sign in as **Administrator** or **Shopper**
- Self-registration for new Shopper accounts
- Default pre-seeded Administrator account:
  - **Username:** `admin`
  - **Password:** `admin`

### Administrator Panel
- **Manage Markets:** Add, view, edit, and delete markets (Market Name & Location)
- **Manage Products:** Add, view, edit, and delete commodities (Name, Category, Unit)
- **Record & Update Prices:** Record daily prices in RWF by selecting a market, product, price, and date; edit, delete, and filter existing records
- **Reports:** View cheapest items, most expensive items, and biggest price changes within a chosen date range

### Shopper Dashboard
- **Search & Compare Prices:** Filter products by name or category and compare latest prices across all markets (cheapest market highlighted in green with potential savings)
- **Price History & Trends:** View historical records with an **UP / DOWN / STABLE** trend indicator and a built-in price trend line chart
- **Shopping List:** Build a multi-item basket with quantities to calculate total cost per market and identify the cheapest market for the whole list
- **Reports:** View cheapest items, most expensive items, and biggest price changes for any date range

## Architecture (MVC + DAO)
The project strictly follows the **Model-View-Controller (MVC)** pattern with a **DAO (Data Access Object)** layer using JDBC `PreparedStatement` queries:

- `src/com/kigalimarket/model/` — `User`, `Market`, `Product`, `PriceRecord`, `ShoppingItem`
- `src/com/kigalimarket/dao/` — `DatabaseConnection`, `UserDAO`, `MarketDAO`, `ProductDAO`, `PriceRecordDAO`
- `src/com/kigalimarket/view/` — `LoginView`, `AdminDashboardView`, `ShopperDashboardView`
- `src/com/kigalimarket/controller/` — `LoginController`, `AdminController`, `ShopperController`
- `src/com/kigalimarket/util/` — `FormatUtil`, `UiTheme`
- `src/smartmarkettracker/` — `SmartMarketTracker` (application entry point)

## Database Schema (SQLite)
Tables are created automatically on startup in `smart_market_tracker.db`:
- `users` (`user_id`, `username`, `password`, `role`)
- `markets` (`market_id`, `name`, `location`)
- `products` (`product_id`, `name`, `category`, `unit`)
- `price_records` (`record_id`, `product_id`, `market_id`, `price`, `recorded_date`)

## Dependencies
Included inside the `lib/` folder:
- `sqlite-jdbc-3.47.1.0.jar` (SQLite JDBC Driver)
- `slf4j-api-2.0.16.jar` (Required runtime logging API for `sqlite-jdbc`)

## How to Run in Apache NetBeans
1. Open **Apache NetBeans** → **File → Open Project...** and select this `225060307` folder.
2. Confirm both `.jar` files in `lib/` are listed under **Libraries** (if not, right-click **Libraries → Add JAR/Folder...** and add both from `lib/`).
3. Press **Shift + F11** (*Clean and Build*), then press **F6** (*Run*).
4. Sign in with `admin` / `admin` to add markets, products, and daily prices, or create a Shopper account via **Create Account**.
