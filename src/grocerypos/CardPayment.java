package grocerypos;

public class CardPayment extends DigitalPayment {
    private static final double CONTACTLESS_LIMIT = 250.00;

    public CardPayment(String paymentID, String billID, PaymentGateway gateway) {
        super(paymentID, billID, gateway);
    }

    @Override
    public String getMethod() {
        return "Card";
    }

    @Override
    public String getVerification() {
        if (total > CONTACTLESS_LIMIT) {
            return "Card PIN";
        }
        return "Contactless";
    }
}
