# ProfitLine – Retail Business Management System

## About the Project

ProfitLine is a Java desktop application designed to help small and medium-sized retail businesses manage their daily operations and monitor their financial performance.

It provides a centralized system for managing products, tracking inventory, recording transactions and generating financial reports.

## Features

- Product management (add, update, view and archive products).
- Inventory and low-stock tracking.
- Sales and purchase management.
- Operating expense recording.
- Dashboard with financial summaries.
- Transaction history.
- Financial reports with date filters.
- Financial charts and PDF report export.
- Role-based access for Owners, Managers and Cashiers.

## Technologies Used

- Java 17+
- Java Swing
- PostgreSQL
- JDBC
- Maven
- FlatLaf
- JFreeChart
- OpenPDF
- jBCrypt

## Architecture

The application follows the Model-View-Controller (MVC) pattern, supported by Service and DAO layers to separate user interface operations, business logic and database operations.

## Financial Calculations

- **Gross Profit** = Revenue − Cost of Goods Sold (COGS).
- **Net Profit** = Gross Profit − Operating Expenses.

Inventory purchases are tracked separately from operating expenses.

## Requirements

- JDK 17 or later
- PostgreSQL
- Maven
- IntelliJ IDEA or another Java IDE

## Installation

1. Clone this repository:

   ```bash
   git clone YOUR_GITHUB_REPOSITORY_URL
