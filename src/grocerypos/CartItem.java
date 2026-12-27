package grocerypos;

public class CartItem {

    private GroceryItem item;
    private int qty;
    private double lineTotal;

    public CartItem(GroceryItem item, int qty) {
        this.item = item;
        this.qty = qty;
        calcLineTotal();
    }

    public GroceryItem getItem() {
        return item;
    }

    public void setItem(GroceryItem item) {
        this.item = item;
        calcLineTotal();
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
        calcLineTotal();
    }

    public double getLineTotal() {
        return lineTotal;
    }

    private void calcLineTotal() {
        if (item != null && qty > 0) {
            lineTotal = item.getPrice() * qty;
        } else {
            lineTotal = 0.0;
        }
    }
}