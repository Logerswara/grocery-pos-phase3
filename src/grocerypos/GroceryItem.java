package grocerypos;

public class GroceryItem {

    private String itemId;
    private String itemName;
    private String category;
    private double price;
    private int stockQty;
    private int reorderLevel;

    public GroceryItem(String itemId, String itemName, String category, double price, int stockQty, int reorderLevel) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.category = category;
        this.price = price;
        this.stockQty = stockQty;
        this.reorderLevel = reorderLevel;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price > 0) {
            this.price = price;
        }
    }

    public int getStockQty() {
        return stockQty;
    }

    public void setStockQty(int stockQty) {
        if (stockQty >= 0) {
            this.stockQty = stockQty;
        }
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        if (reorderLevel >= 0) {
            this.reorderLevel = reorderLevel;
        }
    }

    public boolean hasEnoughStock(int qty) {
        return qty > 0 && qty <= stockQty;
    }

    public boolean isLowStock() {
        return stockQty <= reorderLevel;
    }
}