package model;

import java.time.LocalDateTime;
import java.util.List;

public class Bill {

    private static int counter = 1;   // Auto-increment bill number

    private int billId;
    private LocalDateTime dateTime;
    private List<CartItem> items;

    private double subtotal;
    private double discount;
    private double gst;
    private double finalAmount;

    // Constructor
    public Bill(List<CartItem> items, double subtotal, double discount, double gst, double finalAmount) {
        this.billId = counter++;
        this.dateTime = LocalDateTime.now();
        this.items = items;
        this.subtotal = subtotal;
        this.discount = discount;
        this.gst = gst;
        this.finalAmount = finalAmount;
    }

    // Display bill
    public void display() {
        System.out.println("\n=========== PHARMACY BILL ===========");
        System.out.println("Bill ID: " + billId);
        System.out.println("Date: " + dateTime);
        System.out.println("-------------------------------------");

        for (CartItem item : items) {
            System.out.println(item.getMedicine().getName() +
                               " | Qty: " + item.getQuantity() +
                               " | Price: " + item.getMedicine().getPrice() +
                               " | Total: " + item.getTotalPrice());
        }

        System.out.println("-------------------------------------");
        System.out.println("Subtotal : " + subtotal);
        System.out.println("Discount : " + discount);
        System.out.println("GST      : " + gst);
        System.out.println("-------------------------------------");
        System.out.println("TOTAL    : " + finalAmount);
        System.out.println("=====================================");
    }

    // Getters
    public int getBillId() { return billId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public List<CartItem> getItems() { return items; }
    public double getSubtotal() { return subtotal; }
    public double getDiscount() { return discount; }
    public double getGst() { return gst; }
    public double getFinalAmount() { return finalAmount; }
}