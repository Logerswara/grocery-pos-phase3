package grocerypos;

public class EWalletPayment extends DigitalPayment {

    public EWalletPayment(String paymentID, String billID, PaymentGateway gateway) {
        super(paymentID, billID, gateway);
    }

    @Override
    public String getMethod() {
        return "E-Wallet";
    }

    @Override
    public String getVerification() {
        return "QR scan";
    }
}
