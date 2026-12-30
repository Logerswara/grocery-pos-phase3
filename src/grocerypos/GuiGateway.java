package grocerypos;

import javax.swing.JOptionPane;

// Gateway simulation for the GUI: the user picks the bank's answer in a popup.
public class GuiGateway implements PaymentGateway {

    @Override
    public String requestAuthorize(double amount) {
        String[] options = {"Approve", "Decline", "Timeout"};
        int choice = JOptionPane.showOptionDialog(null,
                String.format("Authorize payment of RM %.2f?", amount),
                "Gateway Simulation", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == 0) {
            return Payment.APPROVED;
        } else if (choice == 1) {
            return DECLINED;
        }
        return TIMEOUT;
    }
}
