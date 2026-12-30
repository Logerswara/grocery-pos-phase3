package grocerypos;

import java.util.Scanner;

public class PaymentUI implements PaymentView {
    private PaymentController controller;
    private Scanner input;

    public PaymentUI(PaymentController controller, Scanner input) {
        this.controller = controller;
        this.input = input;
        controller.setUI(this);
    }

    public void showMenu() {
        String choice;
        do {
            showBills();
            System.out.println("1. Process Cash Payment");
            System.out.println("2. Process Card / E-Wallet Payment");
            System.out.println("3. Generate & Print Receipt");
            System.out.println("0. Exit");
            choice = readText("Choose: ");
            switch (choice) {
                case "1":
                    chooseCash();
                    break;
                case "2":
                    chooseMethod();
                    break;
                case "3":
                    controller.generateReceipt(readText("Bill ID: "));
                    break;
                case "0":
                    System.out.println("Goodbye.");
                    break;
                default:
                    error("Invalid choice.");
            }
        } while (!choice.equals("0"));
    }

    private void showBills() {
        System.out.println("\n===== PAYMENT & RECEIPT =====");
        for (Bill bill : controller.getBills()) {
            System.out.printf("%-6s RM %8.2f  %s%n", bill.getBillID(), bill.getTotal(),
                    bill.getStatus());
        }
        System.out.println("-----------------------------");
    }

    private void chooseCash() {
        String billID = readText("Bill ID: ");
        controller.paymentRequest(billID, enterAmount());
    }

    private double enterAmount() {
        while (true) {
            try {
                double amount = Double.parseDouble(readText("Cash received (RM): "));
                if (amount > 0 && amount <= 100000) {
                    return amount;
                }
            } catch (NumberFormatException e) {
                // Falls through to the message below.
            }
            error("Enter a valid amount, for example 50.00");
        }
    }

    private void chooseMethod() {
        String billID = readText("Bill ID: ");
        String method = readText("1-Card  2-E-Wallet : ");
        if (method.equals("1")) {
            controller.paymentRequest(billID, "Card");
        } else if (method.equals("2")) {
            controller.paymentRequest(billID, "E-Wallet");
        } else {
            error("Invalid payment method.");
        }
    }

    public void showChange(double change) {
        System.out.printf("Payment successful. Change: RM %.2f%n", change);
    }

    public void showSuccessMessage(String method) {
        System.out.println(method + " payment approved. Bill is paid.");
    }

    public void error(String message) {
        System.out.println("ERROR: " + message);
    }

    // Dependency: Receipt is only used as a parameter here.
    public void showReceipt(Receipt receipt) {
        System.out.println();
        System.out.print(receipt.getContent());
        if (readText("1-Print receipt  2-Close : ").equals("1")) {
            controller.printReceiptRequest();
        }
    }

    public void printSuccess(String fileName) {
        System.out.println("Receipt printed to " + fileName);
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }
}
