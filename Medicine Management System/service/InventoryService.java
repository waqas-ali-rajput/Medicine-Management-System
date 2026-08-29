package service;

import model.Medicine;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class InventoryService {

    private ArrayList<Medicine> medicines = new ArrayList<>();

    // ---------------- Inventory Management ----------------

    // Add medicine
    public void addMedicine(Medicine medicine) {
        medicines.add(medicine);
        System.out.println("Medicine added successfully!");
    }

    // Remove medicine by ID
    public void removeMedicine(int id) {
        medicines.removeIf(m -> m.getId() == id);
        System.out.println("Medicine removed (if existed).");
    }

    // Search medicine by name
    public Medicine searchByName(String name) {
        for (Medicine m : medicines) {
            if (m.getName().equalsIgnoreCase(name)) {
                return m;
            }
        }
        return null;
    }

    // Search medicine by ID
    public Medicine searchById(int id) {

        for (Medicine m : medicines) {
            if (m.getId() == id) {
                return m;
            }
        }

        return null;
    }


    // Show expired medicines
    public void showExpiredMedicines() {
        System.out.println("------------------");
        System.out.println("Expired Medicines:");
        for (Medicine m : medicines) {
            if (m.isExpired()) {
                m.display();
            }
        }
    }

    // Show low stock medicines
    public void showLowStock() {
        System.out.println("--------------------");
        System.out.println("Low Stock Medicines:");
        for (Medicine m : medicines) {
            if (m.getStock() < 5) {
                m.display();
            }
        }
    }

    // Display all medicines
    public void displayAll() {
        for (Medicine m : medicines) {
            m.display();
        }
    }

    // ---------------- File Handling ----------------

    // Save medicines to file
    public void saveToFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Medicine m : medicines) {
                String line = m.getId() + "," + m.getName() + "," + m.getPrice() + "," +
                        m.getStock() + "," + m.getExpiryDate() + "," + m.getManufacturer();
                writer.append(line);
                writer.newLine();
            }
            System.out.println("Medicines saved to file.");
        } catch (IOException e) {
            System.out.println("Error saving medicines: " + e.getMessage());
        }
    }

    // Load medicines from file
    public void loadFromFile(String filename) {
        medicines.clear(); // remove existing data
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;

            // Read each line until end of file
            while ((line = reader.readLine()) != null) {

                // Parse the line to create a Medicine object
                String[] parts = line.split(",");

                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                double price = Double.parseDouble(parts[2]);
                int stock = Integer.parseInt(parts[3]);
                LocalDate expiry = LocalDate.parse(parts[4]);
                String manufacturer = parts[5];
                Medicine m = new Medicine(id, name, price, stock, expiry, manufacturer);
                medicines.add(m);
            }
            System.out.println("Medicines loaded from file.");
        } catch (IOException e) {
            System.out.println("Error loading medicines: " + e.getMessage());
        }
    }

    // Optional: Get list of medicines for other classes
    public ArrayList<Medicine> getMedicines() {
        return medicines;
    }
}
