package service;

import model.Cart;
import model.CartItem;
import model.Bill;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class BillingService {

    private static final double TAX_RATE = 0.05;       // 5% GST
    private static final double DISCOUNT_RATE = 0.10;  // 10% discount if subtotal > 500

    // ---------------- Calculations ----------------

    public double calculateSubtotal(Cart cart) {
        return cart.calculateTotal();
    }

    public double calculateDiscount(double subtotal) {
        return subtotal > 500 ? subtotal * DISCOUNT_RATE : 0;
    }

    public double calculateTax(double amountAfterDiscount) {
        return amountAfterDiscount * TAX_RATE;
    }

    // ---------------- Bill Object ----------------

    public Bill generateBillObject(Cart cart) {
        double subtotal = calculateSubtotal(cart);
        double discount = calculateDiscount(subtotal);
        double afterDiscount = subtotal - discount;
        double tax = calculateTax(afterDiscount);
        double finalAmount = afterDiscount + tax;

        // Pass cart items to Bill constructor
        return new Bill(cart.getItems(), subtotal, discount, tax, finalAmount);
    }

    // ---------------- Display Bill ----------------

    public void printBill(Bill bill) {
        bill.display();
        System.out.println("Thank you for visiting!");
    }

    // ---------------- File Saving ----------------

    public void saveBillToFile(String filename, Bill bill) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {

            writer.write("Bill ID: " + bill.getBillId());
            writer.newLine();
            writer.write("DateTime: " + bill.getDateTime());
            writer.newLine();

            for (CartItem item : bill.getItems()) {
                writer.write(item.getMedicine().getName() +
                             " x " + item.getQuantity() +
                             " = " + item.getTotalPrice());
                writer.newLine();
            }

            writer.write("Subtotal: " + bill.getSubtotal());
            writer.newLine();
            writer.write("Discount: " + bill.getDiscount());
            writer.newLine();
            writer.write("GST: " + bill.getGst());
            writer.newLine();
            writer.write("Final Amount: " + bill.getFinalAmount());
            writer.newLine();
            writer.write("-----------------------------------");
            writer.newLine();

            System.out.println("✅ Bill saved successfully.");

        } catch (IOException e) {
            System.out.println("❌ Error saving bill: " + e.getMessage());
        }
    }

    // ---------------- Complete Checkout ----------------

    public void checkout(Cart cart, String filename) {

        Bill bill = generateBillObject(cart);

        printBill(bill);          // Display
        saveBillToFile(filename, bill); // Save to file

        cart.checkout();  // Reduce stock
        cart.clearCart(); // Clear cart
    }
}