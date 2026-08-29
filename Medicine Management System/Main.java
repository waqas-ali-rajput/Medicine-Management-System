import java.util.Scanner;
import model.Medicine;
import service.InventoryService;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        InventoryService inventory = new InventoryService();

        // Load existing medicines from file
        inventory.loadFromFile("data/medicines.txt");

        System.out.println("Welcome to the Pharmacy Inventory Management System!");
        System.out.println("--------------------------------------------------");

        boolean exit = false;

        while (!exit) {
            // Display menu
            System.out.println("\nUser Interface (choose an option):");
            System.out.println("1. View Inventory");
            System.out.println("2. Add Medicine");
            System.out.println("3. Search Medicine");
            System.out.println("4. Remove Medicine");
            System.out.println("5. Exit");
            System.out.println("-------------------");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume leftover newline

           exit = Main.processChoice(choice, inventory, sc);
        }

        sc.close();
    }

    public static boolean processChoice(int choice, InventoryService inventory, Scanner sc) {

            switch (choice) {
                case 1: // View inventory
                    System.out.println("Current Inventory:");
                    inventory.displayAll();
                    inventory.showLowStock();
                    inventory.showExpiredMedicines();
                    System.out.println("--------------------");
                    break;

                case 2: // Add medicine
                    System.out.print("How many medicines do you want to add? ");
                    int medicinesToAdd = sc.nextInt();
                    sc.nextLine(); // consume newline

                    for (int i = 0; i < medicinesToAdd; i++) {
                        System.out.println("Enter details for Medicine " + (i + 1) + ":");
                        Medicine m = new Medicine();
                              m.createMedicines(sc); // assume this method reads details from Scanner
                                inventory.addMedicine(m);
                         System.out.println("DO you want to add more medicine (yes/no)");
                          String ch = sc.nextLine();
                        if(ch.equalsIgnoreCase("yes")){
                            processChoice(2, inventory, sc);
                       }
                        
                    }
                    if (medicinesToAdd > 0) {
                        inventory.saveToFile("data/medicines.txt");
                    }
                    break;

                case 3: // Search medicine
                    System.out.print("Enter the name of the medicine to search: ");
                    String searchName = sc.nextLine();
                    Medicine found = inventory.searchByName(searchName);
                    if (found != null) {
                        found.display();
                    } else {
                        System.out.println("Medicine not found.");
                    }
                    break;

                case 4: // Remove medicine
                    System.out.print("Enter the ID of the medicine to remove: ");
                    int removeId = sc.nextInt();
                    sc.nextLine(); // consume newline
                    inventory.removeMedicine(removeId);
                    inventory.saveToFile("data/medicines.txt");
                    break;

                case 5: // Exit
                    System.out.println("Exiting the system. Goodbye!");
                    return true;

                default:
                    System.out.println("Invalid choice! Please choose 1-5.");
                    return false;
            }
    
    return false;
        }
    
}