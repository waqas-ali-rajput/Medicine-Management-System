package model;

public class CartItem {

    private Medicine medicine;
    private int quantity;

    public CartItem(Medicine medicine, int quantity) {

        if (medicine == null) {
            throw new IllegalArgumentException("Medicine cannot be null");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        if (medicine.isExpired()) {
            throw new IllegalArgumentException("Cannot add expired medicine to cart");
        }

        if (quantity > medicine.getStock()) {
            throw new IllegalArgumentException("Not enough stock available");
        }

        this.medicine = medicine;
        this.quantity = quantity;
    }

    // ---------------- Business Logic ----------------

    public double getTotalPrice() {
        return medicine.getPrice() * quantity;
    }

    // Increase quantity if customer adds same medicine again
    public void increaseQuantity(int qty) {

        if (qty <= 0) {
            System.out.println("Invalid quantity.");
            return;
        }

        if (quantity + qty > medicine.getStock()) {
            System.out.println("Not enough stock available.");
            return;
        }

        quantity += qty;
    }

    // Reduce stock when billing is finalized
    public void finalizeSale() {
        medicine.reduceStock(quantity);
    }

    // Display cart item (for bill)
    public void display() {
        System.out.println(
            medicine.getName() +
            " | Qty: " + quantity +
            " | Price: " + medicine.getPrice() +
            " | Total: " + getTotalPrice()
        );
    }

    // ---------------- Getters ----------------

    public Medicine getMedicine() {
        return medicine;
    }

    public int getQuantity() {
        return quantity;
    }
}

