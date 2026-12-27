package grocerypos.billing;

public class MemberDiscount extends Discount {
    private double discountRate; // e.g., 0.05 for 5%

    public MemberDiscount(String code, String description, double minSpend, boolean active, double discountRate) {
        super(code, description, minSpend, active);
        this.discountRate = Math.max(0.0, discountRate);
    }

    public double getDiscountRate() {
        return discountRate;
    }

    @Override
    public double computeDeduction(double subtotal) {
        if (!isEligible(subtotal)) {
            return 0.00;
        }
        return roundMoney(subtotal * discountRate);
    }
}