# Simple POS - Sales Tracker

A small Java Swing app that lets a shopkeeper record sales and track
how much of each product has been sold.

## Features

- Record a sale (product + quantity), just like a POS entry
- Stock is reduced on every sale; sales are blocked if stock is too low
- Add new products (name, price, starting stock)
- Restock existing products
- Table of price, stock, units sold and revenue per product (low stock shows in red)
- Timestamped sales log and total sales
- Data is saved automatically in the `data/pos.db` SQLite3 database, so it survives restarts

## Requirements

- JDK 11 or newer
- Maven 3.6 or newer

## Build and run

    mvn compile exec:java      # compile and run the app
    mvn package                # build target/simple-pos-1.0.jar
    java -jar target/simple-pos-1.0.jar

## Structure

    pom.xml
    src/main/java/pos/Main.java              entry point
    src/main/java/pos/model/Product.java     product, stock and sales totals
    src/main/java/pos/model/Sale.java        one sale entry
    src/main/java/pos/data/DataStore.java    SQLite3 save / load
    src/main/java/pos/ui/MainFrame.java      the Swing window

## Reset data

Delete the `data/` folder (or `data/pos.db`) to go back to the six starter products.
Run the app from the project folder so `data/` is created there.
