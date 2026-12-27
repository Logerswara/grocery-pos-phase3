package grocerypos;

public class InventoryReport implements Printable {
    private GroceryItem[] itemList;
    private boolean lowStockOnly;

    public InventoryReport(GroceryItem[] itemList) {
        this.itemList = itemList;
        this.lowStockOnly = false;
    }

    public void setLowStockOnly(boolean lowStockOnly) {
        this.lowStockOnly = lowStockOnly;
    }

 
    public GroceryItem[] getLowStockItems() {
        int lowCount = 0;
        for (int i = 0; i < itemList.length; i++) {
            if (itemList[i].isLowStock()) {
                lowCount++;
            }
        }

        GroceryItem[] filteredList = new GroceryItem[lowCount];
        int index = 0;
        for (int i = 0; i < itemList.length; i++) {
            if (itemList[i].isLowStock()) {
                filteredList[index] = itemList[i];
                index++;
            }
        }
        return filteredList;
    }

    @Override
    public boolean print() {
        GroceryItem[] displayList = lowStockOnly ? getLowStockItems() : itemList;

        System.out.println("\n================================================================================");
        if (lowStockOnly) {
            System.out.println("                     INVENTORY REPORT (LOW STOCK ONLY)");
        } else {
            System.out.println("                          FULL INVENTORY REPORT");
        }
        System.out.println("================================================================================");
        System.out.printf("%-10s %-20s %-15s %-12s %-10s %-10s%n",
                "Item ID", "Name", "Category", "Price (RM)", "Stock", "Status");
        System.out.println("--------------------------------------------------------------------------------");

        if (displayList.length == 0) {
            System.out.println("No matching items to display.");
        } else {
            for (int i = 0; i < displayList.length; i++) {
                GroceryItem item = displayList[i];
                String status = item.isLowStock() ? "LOW" : "OK";
                System.out.printf("%-10s %-20s %-15s %-12.2f %-10d %-10s%n",
                        item.getItemId(),
                        item.getItemName(),
                        item.getCategory(),
                        item.getPrice(),
                        item.getStockQty(),
                        status);
            }
        }

        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Total Items Displayed: " + displayList.length);
        System.out.println("================================================================================");
    return true;}
}