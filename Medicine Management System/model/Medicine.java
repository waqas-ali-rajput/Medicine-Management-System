package model;

import java.time.LocalDate;
import java.util.Scanner;

public class Medicine {

    private int id;
    private String name;
    private double price;
    private int stock;
    private LocalDate expiryDate;
    private String manufacturer;

    public Medicine() {
        // Default constructor
    }

    // Constructor
    public Medicine(int id, String name, double price, int stock,
                    LocalDate expiryDate, String manufacturer) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.expiryDate = expiryDate;
        this.manufacturer = manufacturer;
    }

    // ---------------- Business Logic ----------------

    // Check if medicine is expired
    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    // Reduce stock when sold
    public void reduceStock(int quantity) {
        if (quantity <= stock) {
            stock -= quantity;
        } else {
            System.out.println("Not enough stock!");
        }
    }

    // Increase stock when added
    public void increaseStock(int quantity) {
        stock += quantity;
    }

    // Display medicine info
    public void display() {
        System.out.println("---------------------------------");
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Price: " + price);
        System.out.println("Stock: " + stock);
        System.out.println("Expiry Date: " + expiryDate);
        System.out.println("Manufacturer: " + manufacturer);
        System.out.println("Expired: " + (isExpired() ? "YES" : "NO"));
    }


    public void createMedicines(Scanner sc) {

        System.out.print("Enter Medicine ID: ");
        this.id = sc.nextInt();
        sc.nextLine(); // Consume newline
        System.out.print("Enter Medicine Name: ");
        this.name = sc.nextLine();
        System.out.print("Enter Price: ");
        this.price = sc.nextDouble();
        System.out.print("Enter Stock Quantity: ");
        this.stock = sc.nextInt();
        sc.nextLine(); // Consume newline
        System.out.print("Enter Expiry Date (YYYY-MM-DD): ");
        this.expiryDate = LocalDate.parse(sc.nextLine());
        System.out.print("Enter Manufacturer: ");
        this.manufacturer = sc.nextLine();

        System.out.println("Medicine created successfully!");
    }

   // ---------------- Getters (Encapsulation) ----------------
    public int getId() { return id; }
    public String getName() { return name; }
    public int getStock() { return stock; }
    public double getPrice() { return price; }
    public LocalDate getExpiryDate() { return expiryDate; }      // ✅ Added
    public String getManufacturer() { return manufacturer; }     // ✅ Added
}

