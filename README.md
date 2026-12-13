# Laundry Service Management System

**CS/IT OOPROG21 Final Project** | BSCS-2A

**Members:** Baring, Rain · Lugo, Justine · Ordiz, Zyra

## Introduction
The Laundry Service Management System is a desktop application built with Java and Java Swing for small laundry shops. It lets staff register customers, manage services and rates, record orders by weight, compute charges automatically, track each order from Received to Released, record payments, and view receipts and a daily summary. All records are saved in an SQLite database, so the data is still there when the program is reopened.

## Features
- Customer management (add, update, delete)
- Service and rate management (price per kg)
- Order creation with automatic charge computation
- Order status workflow: Received → Washing → Ready for Pickup → Released
- Payment recording (an unpaid order cannot be released)
- Order search by order number or customer name, and filter by status
- Receipt viewing
- Cancellation of unpaid orders that are still at Received
- Daily service summary report
- SQLite database storage with data persistence
- Input validation with clear success and error messages

## Requirements
- JDK 11 or newer
- SQLite JDBC driver, placed in the `lib` folder:
  https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.36.0.3/sqlite-jdbc-3.36.0.3.jar
