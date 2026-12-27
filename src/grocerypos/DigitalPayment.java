package grocerypos;

// Parent of the payments that need approval from the payment gateway.
public abstract class DigitalPayment extends Payment {
    private PaymentGateway gateway;

    public DigitalPayment(String paymentID, String billID, PaymentGateway gateway) {
        super(paymentID, billID);
        this.gateway = gateway;
    }

    // How the customer proves the payment, for example PIN or QR scan.
    public abstract String getVerification();

    @Override
    public String processPayment(double total) {
        this.total = total;
        status = gateway.requestAuthorize(total);
        return status;
    }

    // Used when an approved payment is read back from payments.txt.
    public void restoreApproved(double total) {
        this.total = total;
        this.status = APPROVED;
    }

    @Override
    public String getPayment() {
        return super.getPayment() + "Verified by: " + getVerification() + "\n";
    }

    @Override
    public String toFileLine() {
        return super.toFileLine() + "," + total;
    }
}
