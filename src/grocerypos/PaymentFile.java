package grocerypos;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

// Saves approved payments to a text file and reads them back.
public class PaymentFile {
    private String fileName;

    public PaymentFile(String fileName) {
        this.fileName = fileName;
    }

    public boolean save(Payment payment) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName, true))) {
            writer.println(payment.toFileLine());
            return !writer.checkError();
        } catch (IOException e) {
            return false;
        }
    }

    // Fills the array and returns how many payments were read.
    public int load(Payment[] payments, PaymentGateway gateway) {
        int count = 0;
        try (Scanner reader = new Scanner(new File(fileName))) {
            while (reader.hasNextLine() && count < payments.length) {
                Payment payment = toPayment(reader.nextLine(), gateway);
                if (payment != null) {
                    payments[count] = payment;
                    count++;
                }
            }
        } catch (FileNotFoundException e) {
            return 0; // First run: no payment has been saved yet.
        }
        return count;
    }

    private Payment toPayment(String line, PaymentGateway gateway) {
        String[] data = line.split(",");
        if (data.length != 5) {
            return null;
        }
        try {
            double total = Double.parseDouble(data[3]);
            double amount = Double.parseDouble(data[4]);
            if (data[2].equals("Cash")) {
                CashPayment cash = new CashPayment(data[0], data[1]);
                cash.processPayment(total, amount);
                return cash;
            }
            DigitalPayment digital;
            if (data[2].equals("Card")) {
                digital = new CardPayment(data[0], data[1], gateway);
            } else {
                digital = new EWalletPayment(data[0], data[1], gateway);
            }
            digital.restoreApproved(total);
            return digital;
        } catch (NumberFormatException e) {
            return null; // Skip a damaged line.
        }
    }
}
