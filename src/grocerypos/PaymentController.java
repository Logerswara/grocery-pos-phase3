package grocerypos;

public class PaymentController {
    private static final int MAX_PAYMENTS = 100;

    private Bill[] bills;
    private Payment[] payments;
    private int paymentCount;
    private PaymentFile paymentFile;
    private PaymentGateway gateway;
    private PaymentView ui;
    private Receipt currentReceipt;

    public PaymentController(Bill[] bills, PaymentGateway gateway, PaymentFile paymentFile) {
        this.bills = bills;
        this.gateway = gateway;
        this.paymentFile = paymentFile;
        this.payments = new Payment[MAX_PAYMENTS];
        // Old payments are history only; they keep the payment numbers unique.
        this.paymentCount = paymentFile.load(payments, gateway);
    }

    public void setUI(PaymentView ui) {
        this.ui = ui;
    }

    public Bill[] getBills() {
        return bills;
    }

    // UC10 Process Cash Payment
    public void paymentRequest(String billID, double amount) {
        Bill bill = findPayableBill(billID);
        if (bill == null) {
            return;
        }
        CashPayment cash = new CashPayment(nextPaymentID(), bill.getBillID());
        cash.processPayment(bill.getTotal(), amount);
        completePayment(bill, cash);
    }

    // UC11 Process Card / E-Wallet Payment (overloads the cash version)
    public void paymentRequest(String billID, String type) {
        Bill bill = findPayableBill(billID);
        if (bill == null) {
            return;
        }
        Payment payment; // Parent reference, child object (upcasting)
        if (type.equals("Card")) {
            payment = new CardPayment(nextPaymentID(), bill.getBillID(), gateway);
        } else {
            payment = new EWalletPayment(nextPaymentID(), bill.getBillID(), gateway);
        }
        payment.processPayment(bill.getTotal());
        completePayment(bill, payment);
    }

    // Same steps for every payment type.
    private void completePayment(Bill bill, Payment payment) {
        if (!payment.isApproved()) {
            ui.error(payment.getStatus());
            return;
        }
        bill.updateStatus(Bill.PAID);
        payments[paymentCount] = payment;
        paymentCount++;
        if (!paymentFile.save(payment)) {
            ui.error("Payment is accepted but could not be saved to file.");
        }
        if (payment instanceof CashPayment) {
            CashPayment cash = (CashPayment) payment; // Downcasting
            ui.showChange(cash.getChange());
        } else {
            ui.showSuccessMessage(payment.getMethod());
        }
        generateReceipt(bill.getBillID());
    }

    // UC12 Generate & Print Receipt
    public void generateReceipt(String billID) {
        Bill bill = findBill(billID);
        if (bill == null || !bill.isPaid()) {
            ui.error("This bill has not been paid yet.");
            return;
        }
        Payment payment = findPayment(billID);
        if (payment == null) {
            ui.error("No payment found for this bill.");
            return;
        }
        currentReceipt = new Receipt("R" + payment.getPaymentID().substring(1), bill, payment);
        ui.showReceipt(currentReceipt);
    }

    public void printReceiptRequest() {
        if (currentReceipt.print()) {
            ui.printSuccess(currentReceipt.getFileName());
        } else {
            ui.error("Receipt could not be printed.");
        }
    }

    private Bill findPayableBill(String billID) {
        Bill bill = findBill(billID);
        if (bill == null) {
            ui.error("Bill not found.");
        } else if (bill.isPaid()) {
            ui.error("This bill is already paid.");
            return null;
        } else if (paymentCount == MAX_PAYMENTS) {
            ui.error("Payment storage is full.");
            return null;
        }
        return bill;
    }

    private Bill findBill(String billID) {
        for (int i = 0; i < bills.length; i++) {
            if (bills[i].getBillID().equalsIgnoreCase(billID)) {
                return bills[i];
            }
        }
        return null;
    }

    private Payment findPayment(String billID) {
        // Newest first, so an old payment with the same bill ID is skipped.
        for (int i = paymentCount - 1; i >= 0; i--) {
            if (payments[i].getBillID().equalsIgnoreCase(billID)) {
                return payments[i];
            }
        }
        return null;
    }

    private String nextPaymentID() {
        return String.format("P%03d", paymentCount + 1);
    }
}
