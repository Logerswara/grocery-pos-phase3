package grocerypos;

public class CashPayment extends Payment {
    private double amount;

    public CashPayment(String paymentID, String billID) {
        super(paymentID, billID);
        this.amount = 0;
    }

    // Overriding: customer pays the exact total.
    @Override
    public String processPayment(double total) {
        return processPayment(total, total);
    }

    // Overloading: customer hands over a different amount.
    public String processPayment(double total, double amount) {
        this.total = total;
        this.amount = amount;
        if (amount < total) {
            status = INSUFFICIENT;
        } else {
            status = APPROVED;
        }
        return status;
    }

    public double getAmount() {
        return amount;
    }

    public double getChange() {
        return Math.round((amount - total) * 100) / 100.0;
    }

    @Override
    public String getMethod() {
        return "Cash";
    }

    @Override
    public String getPayment() {
        return super.getPayment()
                + String.format("%-30s %9.2f\n", "Cash (RM)", amount)
                + String.format("%-30s %9.2f\n", "Change (RM)", getChange());
    }

    @Override
    public String toFileLine() {
        return super.toFileLine() + "," + amount;
    }
}
