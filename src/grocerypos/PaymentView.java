package grocerypos;

// What the PaymentController needs from any screen (CLI or GUI).
public interface PaymentView {
    void error(String message);

    void showChange(double change);

    void showSuccessMessage(String method);

    void showReceipt(Receipt receipt);

    void printSuccess(String fileName);
}
