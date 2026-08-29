import java.util.Scanner;

import model.Admin;
import model.Customer;
import model.Medicine;
import model.Cart;

import service.InventoryService;
import service.BillingService;

public class Main3 {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        InventoryService inventory = new InventoryService();
        BillingService billingService = new BillingService();
        Cart cart = new Cart();

        // Default Admin
        Admin admin = new Admin(1, "System Admin", "waqas", "78631");

        inventory.loadFromFile("data/medicine.txt");

        boolean exit = false;

        while (!exit) {

            System.out.println("\n===== PHARMACY MANAGEMENT SYSTEM =====");
            System.out.println("1. Admin Login");
            System.out.println("2. Customer Purchase");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");

            int mainChoice = sc.nextInt();
            sc.nextLine();

            switch (mainChoice) {

                // ---------------- ADMIN PANEL ----------------
                case 1:

                    System.out.print("Enter username: ");
                    String user = sc.nextLine();

                    System.out.print("Enter password: ");
                    String pass = sc.nextLine();

                    if (!admin.login(user, pass)) {
                        System.out.println("Invalid login!");
                        break;
                    }

                    System.out.println("Login successful!");

                    boolean adminExit = false;

                    while (!adminExit) {

                        System.out.println("\n--- ADMIN MENU ---");
                        System.out.println("1. View Inventory");
                        System.out.println("2. Add Medicine");
                        System.out.println("3. Remove Medicine");
                        System.out.println("4. Search Medicine");
                        System.out.println("5. Show Low Stock");
                        System.out.println("6. Show Expired Medicines");
                        System.out.println("7. Back to Main Menu");

                        System.out.print("Choice: ");
                        int choice = sc.nextInt();
                        sc.nextLine();

                        switch (choice) {

                            case 1:
                                inventory.displayAll();
                                break;

                            case 2:

                                System.out.print("How many medicines to add? ");
                                int n = sc.nextInt();
                                sc.nextLine();

                                for (int i = 0; i < n; i++) {

                                    Medicine m = new Medicine();
                                    m.createMedicines(sc);

                                    inventory.addMedicine(m);
                                }

                                inventory.saveToFile("data/medicine.txt");
                                break;

                            case 3:

                                System.out.print("Enter medicine ID: ");
                                int id = sc.nextInt();

                                inventory.removeMedicine(id);

                                inventory.saveToFile("data/medicine.txt");
                                break;

                            case 4:

                                System.out.print("Enter medicine name: ");
                                String name = sc.nextLine();

                                Medicine m = inventory.searchByName(name);

                                if (m != null)
                                    m.display();
                                else
                                    System.out.println("Medicine not found.");

                                break;

                            case 5:
                                inventory.showLowStock();
                                break;

                            case 6:
                                inventory.showExpiredMedicines();
                                break;

                            case 7:
                                adminExit = true;
                                break;

                            default:
                                System.out.println("Invalid option!");
                        }
                    }

                    break;

                // ---------------- CUSTOMER PANEL ----------------
                case 2:

                    System.out.print("Enter Customer ID: ");
                    int cid = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Customer Name: ");
                    String cname = sc.nextLine();

                    System.out.print("Enter Phone: ");
                    String phone = sc.nextLine();

                    Customer customer = new Customer(cid, cname, phone);

                    boolean shopping = true;

                    while (shopping) {

                        System.out.println("\n--- CUSTOMER MENU ---");
                        System.out.println("1. View Medicines");
                        System.out.println("2. Add Medicine to Cart");
                        System.out.println("3. View Cart");
                        System.out.println("4. Checkout");
                        System.out.println("5. Exit Customer");

                        System.out.print("Choice: ");
                        int choice = sc.nextInt();
                        sc.nextLine();

                        switch (choice) {

                            case 1:
                                inventory.displayAll();
                                break;

                            case 2:

                                System.out.print("Enter medicine name: ");
                                String medName = sc.nextLine();

                                Medicine med = inventory.searchByName(medName);

                                if (med == null) {
                                    System.out.println("Medicine not found.");
                                    break;
                                }

                                System.out.print("Enter quantity: ");
                                int qty = sc.nextInt();

                                cart.addItem(med, qty);

                                break;

                            case 3:
                                cart.displayCart();
                                break;

                            case 4:

                                if (cart.getItems().isEmpty()) {
                                    System.out.println("Cart empty.");
                                    break;
                                }

                                var bill = billingService.generateBillObject(cart);

                                billingService.printBill(bill);

                                billingService.saveBillToFile("data/bill.txt", bill);

                                customer.addBill(bill);

                                cart.checkout();
                                cart.clearCart();

                                inventory.saveToFile("data/medicine.txt");

                                break;

                            case 5:
                                shopping = false;
                                break;
                        }
                    }

                    break;

                case 3:
                    exit = true;
                    System.out.println("Thank you for using the system!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }

        sc.close();
    }
}
