package grocerypos;

public class ShoppingCart implements CartAction {

    private CartItem[] items;
    private int count;
    private double subtotal;

    public ShoppingCart() {
        items = new CartItem[50];
        count = 0;
        subtotal = 0.0;
    }

    public ShoppingCart(int size) {
        if (size <= 0) {
            size = 50;
        }
        items = new CartItem[size];
        count = 0;
        subtotal = 0.0;
    }

    public CartItem[] getItems() {
        return items;
    }

    public int getCount() {
        return count;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public int findIndex(String itemId) {
        if (itemId == null) {
            return -1;
        }
        for (int i = 0; i < count; i++) {
            if (items[i] != null && items[i].getItem() != null
                    && itemId.equalsIgnoreCase(items[i].getItem().getItemId())) {
                return i;
            }
        }
        return -1;
    }

    public boolean addItem(GroceryItem item) {
        return addItem(item, 1);
    }

    @Override
    public boolean addItem(GroceryItem item, int qty) {
        if (item == null || qty <= 0) {
            return false;
        }

        int idx = findIndex(item.getItemId());
        if (idx != -1) {
            int newTotal = items[idx].getQty() + qty;
            if (!item.hasEnoughStock(newTotal)) {
                return false;
            }
            items[idx].setQty(newTotal);
        } else {
            if (count >= items.length || !item.hasEnoughStock(qty)) {
                return false;
            }
            items[count] = new CartItem(item, qty);
            count++;
        }

        calcSubtotal();
        return true;
    }

    @Override
    public boolean removeItem(String itemId) {
        int idx = findIndex(itemId);
        if (idx == -1) {
            return false;
        }

        for (int i = idx; i < count - 1; i++) {
            items[i] = items[i + 1];
        }
        items[count - 1] = null;
        count--;

        calcSubtotal();
        return true;
    }

    @Override
    public boolean updateQty(String itemId, int newQty) {
        int idx = findIndex(itemId);
        if (idx == -1 || newQty < 0) {
            return false;
        }

        if (newQty == 0) {
            return removeItem(itemId);
        }

        GroceryItem prod = items[idx].getItem();
        if (prod == null || !prod.hasEnoughStock(newQty)) {
            return false;
        }

        items[idx].setQty(newQty);
        calcSubtotal();
        return true;
    }

    @Override
    public double calcSubtotal() {
        double total = 0.0;
        for (int i = 0; i < count; i++) {
            if (items[i] != null) {
                total = total + items[i].getLineTotal();
            }
        }
        subtotal = total;
        return subtotal;
    }

    @Override
    public String showSummary() {
        if (isEmpty()) {
            return "Cart is empty.";
        }

        calcSubtotal();
        String out = "\n--- CURRENT CART SUMMARY ---\n";
        out = out + "ID       | Item Name            | Qty | Price   | Total\n";
        out = out + "---------------------------------------------------------\n";

        for (int i = 0; i < count; i++) {
            CartItem ci = items[i];
            if (ci != null && ci.getItem() != null) {
                out = out + String.format("%-8s | %-20s | %-3d | %7.2f | %7.2f%n",
                        ci.getItem().getItemId(),
                        ci.getItem().getItemName(),
                        ci.getQty(),
                        ci.getItem().getPrice(),
                        ci.getLineTotal());
            }
        }

        out = out + "---------------------------------------------------------\n";
        out = out + String.format("Total Items: %d | Subtotal: RM %.2f%n", count, subtotal);
        return out;
    }
}