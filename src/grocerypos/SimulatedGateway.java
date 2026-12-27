package grocerypos;

import java.util.Scanner;

// Stands in for a real bank terminal. The user picks the gateway's answer.
public class SimulatedGateway implements PaymentGateway {
    private Scanner input;

    public SimulatedGateway(Scanner input) {
        this.input = input;
    }

    @Override
    public String requestAuthorize(double amount) {
        System.out.printf("%n[Gateway simulation] Authorize RM %.2f%n", amount);
        System.out.print("1-Approve  2-Decline  3-Timeout : ");
        String answer = input.nextLine().trim();
        if (answer.equals("1")) {
            return Payment.APPROVED;
        } else if (answer.equals("2")) {
            return DECLINED;
        }
        return TIMEOUT;
    }
}
