# Electricity Bill Management System

A Java desktop application for electricity office staff to manage consumers, generate monthly bills and track payments.

## How it works

1. The admin logs in.
2. The admin adds consumers (name, address, phone, meter number, connection type).
3. Every month, the admin enters the consumer's current meter reading.
4. The app calculates the bill:
   - Units = current reading - previous reading
   - Energy charge based on units used (different rates for Domestic and Commercial)
   - \+ Fixed charge
   - \+ 16% electricity duty
5. The bill is saved and shown on screen with a due date of 15 days.
6. When the consumer pays, the admin marks the bill as paid.

All data is stored in a MySQL database.

## Features

- Admin login
- Add, search, update and delete consumers
- Automatic bill calculation from meter readings
- Separate rates for Domestic and Commercial connections
- Blocks invalid readings (current lower than previous)
- Blocks duplicate bills for the same month
- View all bills or bills of one consumer
- Mark bills as paid

## Tech Stack

- Java
- Java Swing (GUI)
- JDBC
- MySQL (XAMPP)
