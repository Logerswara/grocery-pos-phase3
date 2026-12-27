package grocerypos;

public class Inventory {

    private GroceryItem[] items;
    private int itemCount;

    public Inventory(int capacity) {
        this.items = new GroceryItem[capacity];
        this.itemCount = 0;
    }

    public int getItemCount() {
        return itemCount;
    }


    public GroceryItem findItem(String id) {
        for (int i = 0; i < itemCount; i++) {
            if (items[i].getItemId().equalsIgnoreCase(id)) {
                return items[i];
            }
        }
        return null;
    }

    
    public boolean saveItem(GroceryItem item) {

        for (int i = 0; i < itemCount; i++) {
            if (items[i].getItemId().equalsIgnoreCase(item.getItemId())) {
                items[i] = item;
                return true;
            }
        }
        
        if (itemCount < items.length) {
            items[itemCount] = item;
            itemCount++;
            return true;
        }
        return false;
    }


    public GroceryItem[] getAllItems() {
        GroceryItem[] currentItems = new GroceryItem[itemCount];
        for (int i = 0; i < itemCount; i++) {
            currentItems[i] = items[i];
        }
        return currentItems;
    }
}