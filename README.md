# FreshTrack: Grocery Expiry and Waste Manager

A Java console application that tracks groceries, alerts you when items are close to expiry, and reports the money lost to waste each month. Data is stored in MySQL using JDBC.

## Features

- Add grocery items with name, category, price, quantity and expiry date
- Alerts for items expiring within 7 days (Expired, Critical, Warning, Notice, Fresh)
- Resolve expired items as Used, Wasted or Partly wasted
- Waste cost = price x wasted quantity
- Monthly waste report with total wasted money, waste by category and waste percentage
- Use-first list (soonest expiry first, using a PriorityQueue)
- Shopping suggestions for items that are wasted repeatedly
- Background alert thread (ScheduledExecutorService)

## Technologies

- Java 17 or newer
- MySQL 8 and JDBC (MySQL Connector/J)
- VS Code and MySQL Workbench

## Project structure

```
src/freshtrack
├── db        Database connection and SQL repositories
├── model     GroceryItem, Category, Status, AlertLevel, WasteEntry, MonthlyReport
├── service   Service interfaces and impl classes
├── ui        Console menu, input and output
├── util      InvalidExpiryDateException
└── Main.java
lib/          MySQL driver jar
schema.sql    Database tables
```

## Setup

1. Install JDK 17+ and MySQL.
2. Create the database and tables by running `schema.sql` in MySQL Workbench.
3. Copy `db.properties.example` to a new file named `db.properties` in the project's top folder, and enter your MySQL password:
   ```
   user=root
   password=YOUR_MYSQL_PASSWORD
   ```
4. Make sure the jar in `lib/` is added to the Java classpath (in VS Code: Java Projects, Referenced Libraries, +).
5. Run `src/freshtrack/Main.java`.

## Menu

1. Add grocery item
2. View inventory (sorted by expiry)
3. Today's alerts
4. Resolve expired items (used / wasted)
5. Use-first list
6. Monthly waste report
7. Shopping suggestions
8. Exit

## Future improvements

- WhatsApp alerts through Twilio
- Web front end with Spring Boot REST APIs

## Author

[Priyaranjan S], [Advanced Java]
