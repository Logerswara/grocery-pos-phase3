package grocerypos;

public class InventoryController {
    private Inventory inventory;

    public InventoryController(Inventory inventory) {
        this.inventory = inventory;
    }

    public Inventory getInventory() {
        return inventory;
    }

    
    public boolean validateItemData(String id, String name, String category, double price, int qty, int reorderLevel) {
        if (id == null || id.trim().isEmpty()) return false;
        if (name == null || name.trim().isEmpty()) return false;
        if (category == null || category.trim().isEmpty()) return false;
        if (price <= 0) return false;
        if (qty < 0 || reorderLevel < 0) return false;
        return true;
    }

    
    public boolean validateValues(double newPrice, int newQty) {
        return newPrice > 0 && newQty >= 0;
    }

 
    public String addItem(String id, String name, String category, double price, int qty, int reorderLevel) {
        if (!validateItemData(id, name, category, price, qty, reorderLevel)) {
            return "ERROR_INVALID_DATA";
        }
        if (inventory.findItem(id) != null) {
            return "ERROR_DUPLICATE_ID";
        }
        GroceryItem newItem = new GroceryItem(id.trim(), name.trim(), category.trim(), price, qty, reorderLevel);
        if (inventory.saveItem(newItem)) {
            return "SUCCESS";
        }
        return "ERROR_INVENTORY_FULL";
    }


    public GroceryItem searchItem(String id) {
        return inventory.findItem(id);
    }


    public String updateItem(String id, double newPrice, int newQty) {
        GroceryItem item = inventory.findItem(id);
        if (item == null) {
            return "ERROR_NOT_FOUND";
        }
        if (!validateValues(newPrice, newQty)) {
            return "ERROR_INVALID_VALUE";
        }
        item.setPrice(newPrice);
        item.setStockQty(newQty);
        inventory.saveItem(item);
        return "SUCCESS";
    }

   
    public InventoryReport generateReport() {
        GroceryItem[] allItems = inventory.getAllItems();
        if (allItems.length == 0) {
            return null;
        }
        return new InventoryReport(allItems);
    }


    public InventoryReport filterLowStock() {
        InventoryReport report = generateReport();
        if (report != null) {
            report.setLowStockOnly(true);
        }
        return report;
    }
}