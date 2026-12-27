package grocerypos.billing;

import grocerypos.GroceryItem;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class TaxCalculator implements Taxable {
    private double taxRate; // e.g., 0.06 for 6%

    public TaxCalculator(double taxRate) {
        this.taxRate = Math.max(0.0, taxRate);
    }

    public double getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(double taxRate) {
        if (taxRate >= 0.0) {
            this.taxRate = taxRate;
        }
    }

    @Override
    public double computeTax(double subtotal, boolean taxExempt) {
        if (taxExempt || subtotal <= 0.0) {
            return 0.00;
        }
        return roundMoney(subtotal * taxRate);
    }

    public double calculateLineTotal(GroceryItem item, int quantity) {
        if (item == null || quantity <= 0 || item.getPrice() <= 0.0) {
            return -1.0;
        }
        return roundMoney(item.getPrice() * quantity);
    }

    public double calculateSubtotal(CartLineItem[] items, int count) {
        double sum = 0.0;
        for (int i = 0; i < count; i++) {
            CartLineItem line = items[i];
            if (line == null || line.getItem() == null || line.getQuantity() <= 0 || line.getItem().getPrice() <= 0.0) {
                return -1.0;
            }
            sum += line.getLineTotal();
        }
        return roundMoney(sum);
    }

    public static double roundMoney(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}