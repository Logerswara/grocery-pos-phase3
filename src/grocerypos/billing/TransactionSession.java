package grocerypos.billing;

import grocerypos.GroceryItem;

public class TransactionSession {
    private final String sessionId;
    private final CartLineItem[] cartItems;
    private int itemCount;
    private boolean taxExempt;
    private String appliedDiscountCode;
    private double subtotal;
    private double taxAmount;
    private double discountAmount;
    private double netPayable;
    private boolean finalized;
    private FinalizedBillRecord finalizedRecord;

    public TransactionSession(String sessionId, int maxItems) {
        this.sessionId = sessionId;
        int safeSize = Math.max(1, maxItems);
        this.cartItems = new CartLineItem[safeSize];
        this.itemCount = 0;
        this.taxExempt = false;
        this.appliedDiscountCode = null;
        this.subtotal = 0.00;
        this.taxAmount = 0.00;
        this.discountAmount = 0.00;
        this.netPayable = 0.00;
        this.finalized = false;
        this.finalizedRecord = null;
    }

    public String getSessionId() {
        return sessionId;
    }

    public int getItemCount() {
        return itemCount;
    }

    public boolean isTaxExempt() {
        return taxExempt;
    }

    public void setTaxExempt(boolean taxExempt) {
        if (!finalized) {
            this.taxExempt = taxExempt;
        }
    }

    public String getAppliedDiscountCode() {
        return appliedDiscountCode;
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

    public boolean isFinalized() {
        return finalized;
    }

    public FinalizedBillRecord getFinalizedRecord() {
        return finalizedRecord;
    }

    public boolean addItem(GroceryItem item, int quantity) {
        if (finalized || item == null || quantity <= 0 || item.getPrice() <= 0.0 || itemCount >= cartItems.length) {
            return false;
        }

        for (int i = 0; i < itemCount; i++) {
            if (cartItems[i].getItem().getItemName().equalsIgnoreCase(item.getItemName())) {
                int newQty = cartItems[i].getQuantity() + quantity;
                cartItems[i].setQuantity(newQty);
                return true;
            }
        }

        cartItems[itemCount++] = new CartLineItem(item, quantity);
        return true;
    }

    public double computeSubtotalAndTax(TaxCalculator taxCalculator) {
        if (finalized || taxCalculator == null || itemCount == 0) {
            return -1.0;
        }
        double sub = taxCalculator.calculateSubtotal(cartItems, itemCount);
        if (sub < 0.0) {
            return -1.0;
        }
        double tax = taxCalculator.computeTax(sub, taxExempt);
        this.subtotal = sub;
        this.taxAmount = tax;
        this.netPayable = TaxCalculator.roundMoney(Math.max(0.0, this.subtotal + this.taxAmount - this.discountAmount));
        return this.netPayable;
    }

    public double applyDiscount(String code, DiscountService discountService, TaxCalculator taxCalculator) {
        if (finalized || discountService == null || taxCalculator == null) {
            return -9.0;
        }
        if (itemCount == 0) {
            return -3.0; // Empty cart
        }
        if (computeSubtotalAndTax(taxCalculator) < 0.0) {
            return -1.0;
        }
        double gross = TaxCalculator.roundMoney(this.subtotal + this.taxAmount);
        double deduction = discountService.calculateDiscount(code, this.subtotal, gross);
        if (deduction < 0.0) {
            return deduction; // Propagate -1.0 or -2.0 status code
        }
        this.appliedDiscountCode = code.trim();
        this.discountAmount = deduction;
        this.netPayable = TaxCalculator.roundMoney(Math.max(0.0, gross - this.discountAmount));
        return this.discountAmount;
    }

    public FinalizedBillRecord finalizeBill(String billId, TaxCalculator taxCalculator, DiscountService discountService) {
        if (finalized || taxCalculator == null || itemCount == 0) {
            return null;
        }
        if (computeSubtotalAndTax(taxCalculator) < 0.0) {
            return null;
        }
        if (appliedDiscountCode != null && discountService != null) {
            double result = applyDiscount(appliedDiscountCode, discountService, taxCalculator);
            if (result < 0.0) {
                return null;
            }
        }

        this.finalized = true;
        this.finalizedRecord = new FinalizedBillRecord(
                billId,
                this.subtotal,
                this.taxAmount,
                this.discountAmount,
                this.netPayable,
                "FINALIZED"
        );
        return this.finalizedRecord;
    }

    public void printReceipt() {
        System.out.println("==========================================");
        System.out.println("Session ID : " + sessionId);
        if (finalizedRecord != null) {
            System.out.println("Bill ID    : " + finalizedRecord.getBillId());
            System.out.println("Status     : " + finalizedRecord.getStatus());
        }
        System.out.println("------------------------------------------");
        for (int i = 0; i < itemCount; i++) {
            CartLineItem line = cartItems[i];
            System.out.printf("%-15s x%-3d RM %7.2f%n",
                    line.getItem().getItemName(),
                    line.getQuantity(),
                    line.getLineTotal());
        }
        System.out.println("------------------------------------------");
        System.out.printf("Subtotal   : RM %7.2f%n", subtotal);
        System.out.printf("Tax        : RM %7.2f%n", taxAmount);
        System.out.printf("Discount   : RM %7.2f%n", discountAmount);
        System.out.printf("Net Payable: RM %7.2f%n", netPayable);
        System.out.println("==========================================");
    }
}