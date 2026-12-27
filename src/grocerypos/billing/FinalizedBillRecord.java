package grocerypos.billing;

public class FinalizedBillRecord {
    private final String billId;
    private final double subtotal;
    private final double taxAmount;
    private final double discountAmount;
    private final double netPayable;
    private final String status;

    public FinalizedBillRecord(String billId, double subtotal, double taxAmount, double discountAmount, double netPayable, String status) {
        this.billId = billId;
        this.subtotal = TaxCalculator.roundMoney(subtotal);
        this.taxAmount = TaxCalculator.roundMoney(taxAmount);
        this.discountAmount = TaxCalculator.roundMoney(discountAmount);
        this.netPayable = TaxCalculator.roundMoney(netPayable);
        this.status = status;
    }

    public String getBillId() {
        return billId;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getNetPayable() {
        return netPayable;
    }

    public String getStatus() {
        return status;
    }
}