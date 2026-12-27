package grocerypos;

// Contract for the external Gateway actor in UC11.
public interface PaymentGateway {
    String DECLINED = "Declined";
    String TIMEOUT = "Timeout";

    // Returns Payment.APPROVED, DECLINED or TIMEOUT.
    String requestAuthorize(double amount);
}
