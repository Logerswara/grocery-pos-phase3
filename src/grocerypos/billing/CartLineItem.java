package grocerypos.billing;

import grocerypos.GroceryItem;

public class CartLineItem {
    private GroceryItem item;
    private int quantity;
    private double lineTotal;

    public CartLineItem(GroceryItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
        recalculateLineTotal();
    }

    public GroceryItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity > 0) {
            this.quantity = quantity;
            recalculateLineTotal();
        }
    }

    public double getLineTotal() {
        return lineTotal;
    }

    public void recalculateLineTotal() {
        if (item != null && quantity > 0 && item.getPrice() > 0) {
            this.lineTotal = TaxCalculator.roundMoney(item.getPrice() * quantity);
        } else {
            this.lineTotal = 0.00;
        }
    }
}