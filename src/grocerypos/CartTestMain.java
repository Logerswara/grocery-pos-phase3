package grocerypos;

import java.util.Scanner;

public class CartTestMain {

    public static void runMenu(Scanner sc, StaffUser staff, CartManager mgr) {
        String name = "Logerswara Sundralingam";
        String role = "Cart & Scanner Operator";
        if (staff != null) {
            name = staff.getStaffName();
            role = staff.getRole();
        }

        System.out.println("\n==========================================");
        System.out.println("  GROCERY POS - CART & SCANNER");
        System.out.println("  Logged in as: " + name + " (" + role + ")");
        System.out.println("==========================================");

        boolean loop = true;
        while (loop) {
            System.out.println("\n1. Scan / Add Item");
            System.out.println("2. Remove / Update Item");
            System.out.println("3. View Cart Summary");
            System.out.println("0. Back");
            System.out.print("Enter option: ");

            String choice = sc.nextLine().trim();
            if (choice.equals("1")) {
                mgr.scanAddItem(sc);
            } else if (choice.equals("2")) {
                mgr.editOrRemoveItem(sc);
            } else if (choice.equals("3")) {
                mgr.viewSummary();
            } else if (choice.equals("0")) {
                loop = false;
            } else {
                System.out.println("Invalid option.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StaffUser staff = new Cashier("C01", "Logerswara Sundralingam", "Counter 1");

        GroceryItem[] list = {
            new GroceryItem("G001", "Gardenia Bread", "Bakery", 4.20, 25, 10),
            new GroceryItem("G002", "Dutch Lady Milk 1L", "Dairy", 7.50, 15, 8),
            new GroceryItem("G003", "Maggi Curry 5-Pack", "Instant Food", 5.80, 12, 15),
            new GroceryItem("G004", "Jasmine Rice 5kg", "Grains", 32.00, 10, 3)
        };

        ShoppingCart cart = new ShoppingCart(50);
        CartManager mgr = new CartManager(cart, list);
        runMenu(sc, staff, mgr);

        sc.close();
    }
}