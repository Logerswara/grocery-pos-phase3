package grocerypos;

import java.util.Scanner;

public class CartManager {

    private ShoppingCart cart;
    private GroceryItem[] catalog;

    public CartManager(ShoppingCart cart, GroceryItem[] catalog) {
        this.cart = cart;
        this.catalog = catalog;
    }

    private GroceryItem findItemById(String id) {
        if (catalog == null || id == null) {
            return null;
        }
        String code = id.trim();
        for (int i = 0; i < catalog.length; i++) {
            GroceryItem g = catalog[i];
            if (g != null && code.equalsIgnoreCase(g.getItemId())) {
                return g;
            }
        }
        return null;
    }

    public void scanAddItem(Scanner sc) {
        System.out.print("Enter Item ID (or 0 to cancel): ");
        String id = sc.nextLine().trim();
        if (id.equals("0")) {
            return;
        }

        GroceryItem item = findItemById(id);
        if (item == null) {
            System.out.println("Invalid Item ID.");
            return;
        }

        System.out.print("Enter qty for " + item.getItemName() + " (Stock: " + item.getStockQty() + "): ");
        int qty;
        try {
            qty = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity.");
            return;
        }

        if (qty <= 0) {
            System.out.println("Quantity must be at least 1.");
            return;
        }

        int inCart = 0;
        int idx = cart.findIndex(item.getItemId());
        if (idx != -1 && cart.getItems()[idx] != null) {
            inCart = cart.getItems()[idx].getQty();
        }

        if (!item.hasEnoughStock(inCart + qty)) {
            System.out.println("Not enough stock. Available: " + item.getStockQty());
            return;
        }

        if (cart.addItem(item, qty)) {
            System.out.println("Added to cart.");
            System.out.println(cart.showSummary());
        } else {
            System.out.println("Failed to add item.");
        }
    }

    public void editOrRemoveItem(Scanner sc) {
        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        System.out.println(cart.showSummary());
        System.out.print("Enter Item ID to edit/remove (or 0 to cancel): ");
        String id = sc.nextLine().trim();
        if (id.equals("0")) {
            return;
        }

        int idx = cart.findIndex(id);
        if (idx == -1) {
            System.out.println("Item not in cart.");
            return;
        }

        System.out.println("1. Remove item");
        System.out.println("2. Update qty");
        System.out.print("Choose: ");
        String opt = sc.nextLine().trim();

        if (opt.equals("1")) {
            System.out.print("Confirm remove? (Y/N): ");
            String ans = sc.nextLine().trim();
            if (ans.equalsIgnoreCase("Y")) {
                cart.removeItem(id);
                System.out.println("Item removed.");
                System.out.println(cart.showSummary());
            } else {
                System.out.println("Cancelled.");
            }
        } else if (opt.equals("2")) {
            System.out.print("Enter new qty (0 to remove): ");
            int newQty;
            try {
                newQty = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid quantity.");
                return;
            }

            if (newQty < 0) {
                System.out.println("Invalid quantity.");
                return;
            }

            GroceryItem item = cart.getItems()[idx].getItem();
            if (newQty > 0 && item != null && !item.hasEnoughStock(newQty)) {
                System.out.println("Not enough stock.");
                return;
            }

            if (cart.updateQty(id, newQty)) {
                System.out.println("Cart updated.");
                System.out.println(cart.showSummary());
            } else {
                System.out.println("Could not update qty.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    public void viewSummary() {
        System.out.println(cart.showSummary());
    }
}