import java.util.Scanner;
import model.Medicine;
import model.Cart;
import service.InventoryService;
import service.BillingService;

public class Main2 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        InventoryService inventory = new InventoryService();
        Cart cart = new Cart();
        BillingService billingService = new BillingService();

        // Load existing medicines from file
        inventory.loadFromFile("data/medicines.txt");

        System.out.println("Welcome to the Pharmacy Management System!");
        System.out.println("-----------------------------------------");

        boolean exit = false;

        while (!exit) {
            System.out.println("\nMain Menu (choose an option):");
            System.out.println("1. View Inventory");
            System.out.println("2. Add Medicine to Inventory");
            System.out.println("3. Search Medicine");
            System.out.println("4. Remove Medicine from Inventory");
            System.out.println("5. Add Medicine to Cart");
            System.out.println("6. View Cart");
            System.out.println("7. Checkout");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume leftover newline

            switch (choice) {
                case 1:
                    inventory.displayAll();
                    inventory.showLowStock();
                    inventory.showExpiredMedicines();
                    break;

                case 2:
                    System.out.print("How many medicines to add? ");
                    int n = sc.nextInt();
                    sc.nextLine();
                    for (int i = 0; i < n; i++) {
                        Medicine m = new Medicine();
                        m.createMedicines(sc); // method in your Medicine class to read details
                        inventory.addMedicine(m);
                    }
                    inventory.saveToFile("data/medicine.txt");
                    break;

                case 3:
                    System.out.print("Enter medicine name to search: ");
                    String name = sc.nextLine();
                    Medicine found = inventory.searchByName(name);
                    if (found != null) {
                        found.display();
                    } else {
                        System.out.println("Medicine not found.");
                    }
                    break;

                case 4:
                    System.out.print("Enter medicine ID to remove: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    inventory.removeMedicine(id);
                    inventory.saveToFile("data/medicine.txt");
                    break;

                case 5:
                    System.out.print("Enter medicine name to add to cart: ");
                    String medName = sc.nextLine();
                    Medicine med = inventory.searchByName(medName);
                    if (med != null) {
                        System.out.print("Enter quantity: ");
                        int qty = sc.nextInt();
                        sc.nextLine();
                        if (qty <= med.getStock()) {
                            cart.addItem(med, qty);
                            System.out.println("Added to cart!");
                        } else {
                            System.out.println("❌ Not enough stock!");
                        }
                    } else {
                        System.out.println("Medicine not found.");
                    }
                    break;

                case 6:
                    System.out.println("Cart Items:");
                    if (cart.getItems().isEmpty()) {
                        System.out.println("Cart is empty.");
                    } else {
                        cart.getItems().forEach(item -> {
                            System.out.println(item.getMedicine().getName() +
                                               " x " + item.getQuantity() +
                                               " = " + item.getTotalPrice());
                        });
                        System.out.println("Cart Total: " + cart.calculateTotal());
                    }
                    break;

                case 7:
                    if (cart.getItems().isEmpty()) {
                        System.out.println("Cart is empty. Add items first.");
                    } else {
                        billingService.checkout(cart, "data/bill.txt");
                        inventory.saveToFile("data/medicine.txt"); // update stock
                    }
                    break;

                case 8:
                    System.out.println("Exiting. Goodbye!");
                    exit = true;
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }

        sc.close();
    }
}