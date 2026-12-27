package grocerypos;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Receipt implements Printable {
    private static final String FOLDER = "receipts";

    private String receiptID;
    // Aggregation: Bill and Payment exist without the Receipt.
    private Bill bill;
    private Payment payment;

    public Receipt(String receiptID, Bill bill, Payment payment) {
        this.receiptID = receiptID;
        this.bill = bill;
        this.payment = payment;
    }

    public String getReceiptID() {
        return receiptID;
    }

    public String getFileName() {
        return FOLDER + "/" + receiptID + ".txt";
    }

    public String getContent() {
        String line = "----------------------------------------\n";
        return line + "             GROCERY RECEIPT\n" + line
                + "Receipt ID : " + receiptID + "\n"
                + bill.getBill() + line
                + payment.getPayment() + line
                + "       Thank you. Please come again.\n" + line;
    }

    // Printing is simulated by writing the receipt to a text file.
    @Override
    public boolean print() {
        new File(FOLDER).mkdirs();
        try (PrintWriter writer = new PrintWriter(new FileWriter(getFileName()))) {
            writer.print(getContent());
            return !writer.checkError();
        } catch (IOException e) {
            return false;
        }
    }
}
