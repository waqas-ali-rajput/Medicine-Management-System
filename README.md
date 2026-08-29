# Medicine Management System

A Java-based Medicine Management System designed to manage medicines, customers, billing, and inventory operations efficiently through separate Admin and Customer panels.

## Features

### Admin Module
- Add new medicines
- Update medicine details
- Delete medicines
- Manage inventory
- View customer information
- Generate bills

### Customer Module
- Browse available medicines
- Add medicines to cart
- Purchase medicines
- View bill details

### Inventory Management
- Track medicine stock
- Update inventory automatically after sales
- Prevent out-of-stock purchases

### Billing System
- Generate customer bills
- Calculate total purchase amount
- Manage transaction records

## Project Structure

```text
Medicine-Management-System/
│
├── model/
│   ├── Admin.java
│   ├── Bill.java
│   ├── Cart.java
│   ├── CartItem.java
│   ├── Customer.java
│   ├── Medicine.java
│   └── User.java
│
├── service/
│   ├── BillingService.java
│   └── InventoryService.java
│
├── AdminPanel.java
├── CustomerPanel.java
├── Main.java
├── Main2.java
├── Main3.java
├── MainGUI.java
└── README.md
