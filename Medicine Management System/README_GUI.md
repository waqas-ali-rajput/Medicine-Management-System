# Pharmacy Management System - GUI

A Java Swing GUI for the Medicine/Pharmacy Management System. Reuses all
existing `model` and `service` classes - no rewrites of business logic.

## Files added

- `MainGUI.java` - entry point with home screen + login + customer setup
- `AdminPanel.java` - admin dashboard (inventory CRUD, low stock & expired filters, search)
- `CustomerPanel.java` - customer shopping (browse, cart, checkout with bill receipt)

The original console versions (`Main.java`, `Main2.java`, `Main3.java`)
are untouched and still work.

## How to compile

From inside the `Medicine Management System` folder:

```bash
javac MainGUI.java AdminPanel.java CustomerPanel.java
```

This will also pick up the `model/*.java` and `service/*.java` files.

## How to run

```bash
java MainGUI
```

Make sure the `data/` folder (with `medicine.txt`) exists in the working
directory. Note: there's a folder called `Data` (capital D) in the
project - on Linux/Mac, rename it to `data` (lowercase) since the Java
code uses `data/medicine.txt`. On Windows it doesn't matter.

## Default admin credentials

- Username: `waqas`
- Password: `78631`

(Same as in `Main3.java`.)

## Features

### Home screen
Two cards: Admin Login and Customer.

### Admin panel
- View all medicines in a table (with status: OK / Low Stock / Expired)
- Add medicine (form dialog with validation - duplicate ID check, date format check)
- Remove medicine (with confirmation)
- Search by name
- Filter: Low Stock (<5) / Expired
- Auto-saves to `data/medicine.txt` on every change

### Customer panel
- Header shows customer name, ID, and phone
- Left side: available medicines (excludes expired and out-of-stock)
- Right side: cart with live subtotal
- Add to cart with quantity spinner
- Remove individual cart items / Clear cart
- Checkout shows a styled bill receipt with subtotal, discount, GST (5%), and final total
- Bill is appended to `data/bill.txt`
- Stock is automatically reduced and saved after checkout
- Same business rules as the console version: 10% discount on subtotal > 500, 5% GST

## Notes

- The original `Main.java` references `data/medicines.txt` (with an "s")
  but the rest of the codebase and the actual data file use
  `data/medicine.txt`. The GUI follows the majority and uses
  `data/medicine.txt`.
- Built and tested with OpenJDK 21. Should work on Java 11+.
