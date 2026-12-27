package grocerypos;

import grocerypos.GroceryItem;

// One line in a bill: a grocery item and the quantity bought.
public class BillItem {
    private GroceryItem item;
    private double price; // Price when the bill is made
    private int quantity;

    public BillItem(GroceryItem item, int quantity) {
        this.item = item;
        this.price = item.getPrice();
        setQuantity(quantity);
    }

    public String getName() {
        return item.getItemName();
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return price * quantity;
    }
}
