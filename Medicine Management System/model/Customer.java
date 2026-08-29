package model;

import java.util.ArrayList;

public class Customer extends User {

    private String phone;
    private ArrayList<Bill> purchaseHistory;

    public Customer(int id, String name, String phone) {
        super(id, name);
        this.phone = phone;
        this.purchaseHistory = new ArrayList<>();
    }

    // Add bill to history
    public void addBill(Bill bill) {
        purchaseHistory.add(bill);
    }

    // Show purchase history
    public void showPurchaseHistory() {

        if (purchaseHistory.isEmpty()) {
            System.out.println("No purchases yet.");
            return;
        }

        System.out.println("\nPurchase History of " + name);

        for (Bill bill : purchaseHistory) {
            bill.display();
        }
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public void displayInfo() {
        System.out.println("Customer ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Phone: " + phone);
    }
}