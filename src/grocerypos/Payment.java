package grocerypos;

// Abstract parent of every payment type.
public abstract class Payment {
    public static final String APPROVED = "Approved";
    public static final String INSUFFICIENT = "Insufficient cash";

    private String paymentID;
    private String billID;
    protected double total;
    protected String status;

    public Payment(String paymentID, String billID) {
        this.paymentID = paymentID;
        this.billID = billID;
        this.total = 0;
        this.status = "Pending";
    }

    // Each subclass decides how the payment is processed.
    public abstract String processPayment(double total);

    public abstract String getMethod();

    public String getPaymentID() {
        return paymentID;
    }

    public String getBillID() {
        return billID;
    }

    public double getTotal() {
        return total;
    }

    public String getStatus() {
        return status;
    }

    public boolean isApproved() {
        return status.equals(APPROVED);
    }

    // Returns the payment information that is shown on the receipt.
    public String getPayment() {
        return "Payment ID : " + paymentID + "\n"
                + "Method     : " + getMethod() + "\n"
                + "Status     : " + status + "\n";
    }

    // One line of payments.txt. Subclasses add their own last value.
    public String toFileLine() {
        return paymentID + "," + billID + "," + getMethod() + "," + total;
    }
}
