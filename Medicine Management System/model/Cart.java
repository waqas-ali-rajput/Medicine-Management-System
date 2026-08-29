package model;

import java.util.ArrayList;

public class Cart {

    private ArrayList<CartItem> items = new ArrayList<>();

    // ---------------- Add Item ----------------

    public void addItem(Medicine medicine, int quantity) {

        if (medicine == null) {
            System.out.println("Medicine not found.");
            return;
        }

        if (medicine.isExpired()) {
            System.out.println("Cannot add expired medicine.");
            return;
        }

        if (quantity > medicine.getStock()) {
            System.out.println("Not enough stock available.");
            return;
        }

        // Check if medicine already exists in cart
        for (CartItem item : items) {
            if (item.getMedicine().getId() == medicine.getId()) {
                item.increaseQuantity(quantity);
                return;
            }
        }

        // If medicine not already in cart
        items.add(new CartItem(medicine, quantity));
    }

    // ---------------- Remove Item ----------------

    public void removeItem(int medicineId) {

        boolean removed = items.removeIf(
                item -> item.getMedicine().getId() == medicineId
        );

        if (removed)
            System.out.println("Item removed from cart.");
        else
            System.out.println("Item not found in cart.");
    }

    // ---------------- Calculate Total ----------------

    public double calculateTotal() {

        double total = 0;

        for (CartItem item : items) {
            total += item.getTotalPrice();
        }

        return total;
    }

    // ---------------- Display Cart ----------------

    public void displayCart() {

        if (items.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        System.out.println("------ Cart Items ------");

        for (CartItem item : items) {
            item.display();
        }

        System.out.println("------------------------");
        System.out.println("Subtotal: " + calculateTotal());
    }

    // ---------------- Finalize Sale ----------------

    public void checkout() {

        for (CartItem item : items) {
            item.finalizeSale(); // reduce stock
        }

        System.out.println("Stock updated after purchase.");
    }

    // ---------------- Clear Cart ----------------

    public void clearCart() {
        items.clear();
    }

    // Getter
    public ArrayList<CartItem> getItems() {
        return items;
    }
}
