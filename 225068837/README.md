 # Imizi Fresh – Fresh Produce Delivery Desktop App (Java Swing + MySQL)

Imizi Fresh is a Java Swing desktop application connected to MySQL that connects households, vendors (farms), and an administrator for ordering and delivering fresh produce.

## Tech Stack
- **Language:** Java 17
- **GUI:** Java Swing (Maven project in NetBeans)
- **Database:** MySQL 8 (`imizi_fresh`), using `mysql-connector-j 8.4.0`
- **Architecture:** MVC (`rw.imizi.model`, `rw.imizi.view`, `rw.imizi.controller`)

## Features
### Customer (Household)
- Sign in or create an account
- Home dashboard: Products available, My orders, On the way
- Browse/search products, add to cart
- Shopping cart with subtotals and remove item
- Checkout with delivery address, delivery time slot, and simulated Mobile Money payment
- Stock validation: if any item is short, nothing is ordered
- Order tracking with progress bar: `PLACED → PACKED → OUT FOR DELIVERY → DELIVERED`

### Vendor (Farm)
- Dashboard: My sales (RWF), Orders to deliver, Low stock (<10), **Profit / Loss (RWF)**
- Add products and update stock
- View orders with **Customer name**
- Advance order status (`Next status`)

### Admin
- Dashboard: Total sales (RWF), Orders to deliver, Vendors to approve, **Profit / Loss (RWF)**
- View all products and all orders with customer names
- Approve pending vendor accounts

### Innovation: Profit / Loss Calculator
Each product has a cost price (`cost_rwf`). When an order is placed, `cost_price` is saved in `order_items`. Profit is calculated live as:
`SUM((unit_price - cost_price) * qty)`
- Green `+` value = **Profit**
- Red `-` value = **Loss**

## Database Setup
1. Open MySQL Workbench and connect to `Local instance MySQL80` (user `root`, password `1234`).
2. Run the SQL script `imizi_fresh.sql` (creates database `imizi_fresh`, 5 tables, demo data, and `orders_summary` view).
3. If your MySQL root password is different, update it in `src/main/java/rw/imizi/model/DBConnection.java`.

### Tables
- `users` (`CUSTOMER`, `VENDOR`, `ADMIN`, with `APPROVED` / `PENDING` status)
- `products` (`vendor_id`, `name`, `unit`, `price_rwf`, `cost_rwf`, `stock`)
- `cart` (`customer_id`, `product_id`, `qty`)
- `orders` (`customer_id`, `customer_name`, `total_rwf`, `address`, `delivery_time`, `mobile_money`, `payment_ref`, `status`, `due_at`)
- `order_items` (`order_id`, `product_id`, `product_name`, `qty`, `unit_price`, `cost_price`, `subtotal`, `vendor_id`)
- View: `orders_summary` (items, customer name, vendor, totals, due, profit)

## Default Demo Accounts
| Role | Name | Email | Password |
|---|---|---|---|
| CUSTOMER | Demo Household | home@imizi.rw | password123 |
| VENDOR | Kimironko Farm | kimironko@imizi.rw | password123 |
| ADMIN | System Admin | admin@imizi.rw | password123 |

## How to Run
1. Open the project in Apache NetBeans (Maven project).
2. Ensure MySQL80 is running and the `imizi_fresh` database is created.
3. Right-click `rw.imizi.Main` → **Run File**.

## Demo Journey
1. Sign in as Customer `home@imizi.rw` / `password123`.
2. Add `2 Tomatoes` to cart → Checkout → enter address + `0781234567` → **Pay now**.
3. Sign out → sign in as Vendor `kimironko@imizi.rw` / `password123`.
4. Open **Orders** → click **Next status** to advance the order.
5. Sign out → sign in as Customer → **Track order** → **Refresh**.
6. Sign out → sign in as Admin `admin@imizi.rw` / `password123` to view all orders and totals.