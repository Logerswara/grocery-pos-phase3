package grocerypos.billing;

public interface Taxable {
    double computeTax(double subtotal, boolean taxExempt);
}