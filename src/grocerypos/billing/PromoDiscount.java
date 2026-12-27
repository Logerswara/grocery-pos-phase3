package grocerypos.billing;

public class PromoDiscount extends Discount {
    private double flatAmount;

    public PromoDiscount(String code, String description, double minSpend, boolean active, double flatAmount) {
        super(code, description, minSpend, active);
        this.flatAmount = Math.max(0.0, roundMoney(flatAmount));
    }

    public double getFlatAmount() {
        return flatAmount;
    }

    @Override
    public double computeDeduction(double subtotal) {
        if (!isEligible(subtotal)) {
            return 0.00;
        }
        return roundMoney(Math.min(flatAmount, subtotal));
    }
}