package grocerypos;

import grocerypos.GroceryItem;

// The finalized bill that the cashier collects payment for.
public class Bill {
    public static final String UNPAID = "Unpaid";
    public static final String PAID = "Paid";
    private static final int MAX_ITEMS = 50;

    private String billID;
    private BillItem[] items;
    private int itemCount;
    private double discount;
    private double tax;
    private String status;

    public Bill(String billID, double discount, double tax) {
        this.billID = billID;
        this.discount = discount;
        this.tax = tax;
        this.items = new BillItem[MAX_ITEMS];
        this.itemCount = 0;
        this.status = UNPAID;
    }

    // Composition: the Bill creates and owns its BillItem objects.
    public void addItem(GroceryItem item, int quantity) {
        if (itemCount == MAX_ITEMS) {
            throw new IllegalStateException("Bill is full.");
        }
        items[itemCount] = new BillItem(item, quantity);
        itemCount++;
    }

    public double getSubtotal() {
        double subtotal = 0;
        for (int i = 0; i < itemCount; i++) {
            subtotal += items[i].getSubtotal();
        }
        return subtotal;
    }

    // Rounded to 2 decimal places so that RM amounts compare correctly.
    public double getTotal() {
        return Math.round((getSubtotal() - discount + tax) * 100) / 100.0;
    }

    public String getBillID() {
        return billID;
    }

    public String getStatus() {
        return status;
    }

    public boolean isPaid() {
        return status.equals(PAID);
    }

    public void updateStatus(String status) {
        if (!status.equals(PAID) && !status.equals(UNPAID)) {
            throw new IllegalArgumentException("Unknown bill status: " + status);
        }
        this.status = status;
    }

    // Returns the bill details that are shown on the receipt.
    public String getBill() {
        String details = "Bill ID : " + billID + "\n";
        for (int i = 0; i < itemCount; i++) {
            details += String.format("%-17s %3d x %7.2f %8.2f\n", items[i].getName(),
                    items[i].getQuantity(), items[i].getPrice(), items[i].getSubtotal());
        }
        details += String.format("%-30s %9.2f\n", "Subtotal (RM)", getSubtotal());
        details += String.format("%-30s %9.2f\n", "Discount (RM)", 0 - discount);
        details += String.format("%-30s %9.2f\n", "Tax (RM)", tax);
        details += String.format("%-30s %9.2f\n", "TOTAL (RM)", getTotal());
        return details;
    }
}
