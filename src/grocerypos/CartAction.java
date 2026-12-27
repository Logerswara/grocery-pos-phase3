package grocerypos;

public interface CartAction {

    boolean addItem(GroceryItem item, int qty);
    boolean removeItem(String itemId);
    boolean updateQty(String itemId, int newQty);
    double calcSubtotal();
    String showSummary();
}