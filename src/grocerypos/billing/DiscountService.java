package grocerypos.billing;

public class DiscountService {
    private Discount[] policies;
    private int policyCount;

    public DiscountService(int capacity) {
        int safeCapacity = Math.max(1, capacity);
        this.policies = new Discount[safeCapacity];
        this.policyCount = 0;
    }

    public boolean addPolicy(Discount policy) {
        if (policy == null || policyCount >= policies.length) {
            return false;
        }
        policies[policyCount++] = policy;
        return true;
    }

    public Discount findPolicyByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        String target = code.trim();
        for (int i = 0; i < policyCount; i++) {
            if (policies[i].getCode().equalsIgnoreCase(target)) {
                return policies[i];
            }
        }
        return null;
    }

    public double calculateDiscount(String code, double subtotal, double grossAmount) {
        Discount policy = findPolicyByCode(code);
        if (policy == null || !policy.isActive()) {
            return -1.0; // Invalid or expired code
        }
        if (subtotal < policy.getMinSpend()) {
            return -2.0; // Minimum spend not met
        }
        double deduction = policy.computeDeduction(subtotal);
        if (deduction > grossAmount) {
            deduction = grossAmount;
        }
        return TaxCalculator.roundMoney(deduction);
    }
}
