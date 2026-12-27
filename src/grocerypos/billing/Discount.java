package grocerypos.billing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class Discount {
    private String code;
    private String description;
    private double minSpend;
    private boolean active;

    protected Discount(String code, String description, double minSpend, boolean active) {
        this.code = code;
        this.description = description;
        this.minSpend = Math.max(0.0, roundMoney(minSpend));
        this.active = active;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public double getMinSpend() {
        return minSpend;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isEligible(double subtotal) {
        return active && subtotal >= minSpend;
    }

    public abstract double computeDeduction(double subtotal);

    protected static double roundMoney(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}