package grocerypos;

import java.util.Scanner;

public class InventoryPage {
    private InventoryController controller;
    private Scanner scanner;

    public InventoryPage(InventoryController controller, Scanner scanner) {
        this.controller = controller;
        this.scanner = scanner;
    }

    public void displayInventoryMenu(User user) {
        int choice = -1;
        while (choice != 0) {
            System.out.println("\n==========================================");
            System.out.println("  GROCERY POS - INVENTORY MANAGEMENT");
            System.out.println("  Logged in as: " + user.getName() + " (" + user.getRole() + ")");
            System.out.println("==========================================");
            System.out.println("1. Add Grocery Item (UC01)");
            System.out.println("2. Update Stock & Price (UC02)");
            System.out.println("3. View Inventory Report (UC03)");
            System.out.println("0. Back / Exit");
            System.out.print("Select option: ");

            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
            } else {
                scanner.nextLine();
                displayErrorMessage("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    selectAddItem();
                    break;
                case 2:
                    selectUpdateStockPrice();
                    break;
                case 3:
                    selectViewInventoryReport();
                    break;
                case 0:
                    System.out.println("Exiting Inventory Management...");
                    break;
                default:
                    displayErrorMessage("Invalid option. Please choose 0-3.");
            }
        }
    }


    public void selectAddItem() {
        System.out.println("\n--- ADD NEW GROCERY ITEM ---");
        boolean added = false;

        while (!added) {
            System.out.print("Enter Item ID (or '0' to cancel): ");
            String id = scanner.nextLine();
            if (id.equals("0")) return;

            System.out.print("Enter Item Name: ");
            String name = scanner.nextLine();

            System.out.print("Enter Category: ");
            String category = scanner.nextLine();

            double price = readDouble("Enter Unit Price (RM): ");
            int qty = readInt("Enter Stock Quantity: ");
            int reorderLevel = readInt("Enter Reorder Level: ");

            String result = controller.addItem(id, name, category, price, qty, reorderLevel);

            if (result.equals("SUCCESS")) {
                displaySuccessMessage("Grocery item '" + name + "' added successfully!");
                added = true;
            } else if (result.equals("ERROR_DUPLICATE_ID")) {
                displayErrorMessage("Item ID already exists. Please enter a unique ID.");
            } else if (result.equals("ERROR_INVENTORY_FULL")) {
                displayErrorMessage("Inventory storage is full.");
                return;
            } else {
                displayErrorMessage("Invalid data! Fields cannot be empty, price must be > 0, and stock/reorder >= 0.");
            }
        }
    }

 
    public void selectUpdateStockPrice() {
        System.out.println("\n--- UPDATE STOCK & PRICE ---");
        if (controller.getInventory().getItemCount() == 0) {
            displayErrorMessage("Inventory is empty. Add items first.");
            return;
        }

        GroceryItem item = null;
        while (item == null) {
            System.out.print("Enter Item ID to update (or '0' to cancel): ");
            String id = scanner.nextLine();
            if (id.equals("0")) return;

            item = controller.searchItem(id);
            if (item == null) {
                displayErrorMessage("Item not found. Please try again.");
            }
        }

        System.out.println("\nCurrent Item Details:");
        System.out.println("  ID          : " + item.getItemId());
        System.out.println("  Name        : " + item.getItemName());
        System.out.println("  Category    : " + item.getCategory());
        System.out.printf("  Unit Price  : RM %.2f%n", item.getPrice());
        System.out.println("  Stock Qty   : " + item.getStockQty());

        boolean updated = false;
        while (!updated) {
            double newPrice = readDouble("\nEnter New Unit Price (RM): ");
            int newQty = readInt("Enter New Stock Quantity: ");

            String result = controller.updateItem(item.getItemId(), newPrice, newQty);
            if (result.equals("SUCCESS")) {
                displaySuccessMessage("Item '" + item.getItemId() + "' updated successfully!");
                updated = true;
            } else {
                displayErrorMessage("Invalid price or stock! Price must be > 0 and stock >= 0.");
            }
        }
    }


    public void selectViewInventoryReport() {

        Printable report = controller.generateReport();

        if (report == null) {
            displayErrorMessage("No items in inventory.");
            return;
        }

        report.print();

        System.out.print("\nFilter Low Stock items only? (Y/N): ");
        String filterChoice = scanner.nextLine();
        if (filterChoice.equalsIgnoreCase("Y")) {
            Printable filteredReport = controller.filterLowStock();
            if (filteredReport != null) {
                filteredReport.print();
            }
        }
    }

    public void displaySuccessMessage(String msg) {
        System.out.println("[SUCCESS] " + msg);
    }

    public void displayErrorMessage(String msg) {
        System.out.println("[ERROR] " + msg);
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextDouble()) {
                double val = scanner.nextDouble();
                scanner.nextLine();
                return val;
            } else {
                scanner.nextLine();
                displayErrorMessage("Please enter a valid decimal number.");
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int val = scanner.nextInt();
                scanner.nextLine();
                return val;
            } else {
                scanner.nextLine();
                displayErrorMessage("Please enter a valid whole number.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        User manager = new StoreManager("M001", "Kirtesshwara Rao");

        Inventory inventory = new Inventory(100);

        inventory.saveItem(new GroceryItem("G001", "Gardenia Bread", "Bakery", 4.20, 25, 10));
        inventory.saveItem(new GroceryItem("G002", "Dutch Lady Milk 1L", "Dairy", 7.50, 5, 8));
        inventory.saveItem(new GroceryItem("G003", "Maggi Curry 5-Pack", "Instant Food", 5.80, 12, 15));

        InventoryController controller = new InventoryController(inventory);
        InventoryPage page = new InventoryPage(controller, scanner);

        page.displayInventoryMenu(manager);
        scanner.close();
    }
}