package grocerypos;

import java.util.Scanner;
import grocerypos.billing.*;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // starting stock
        Inventory inv = new Inventory(100);
        GroceryItem item1 = new GroceryItem("G001", "Gardenia Bread", "Bakery", 4.20, 25, 10);
        GroceryItem item2 = new GroceryItem("G002", "Dutch Lady Milk 1L", "Dairy", 7.50, 15, 8);
        GroceryItem item3 = new GroceryItem("G003", "Maggi Curry 5-Pack", "Instant Food", 5.80, 12, 15);
        GroceryItem item4 = new GroceryItem("G004", "Jasmine Rice 5kg", "Grains", 32.00, 10, 3);
        inv.saveItem(item1);
        inv.saveItem(item2);
        inv.saveItem(item3);
        inv.saveItem(item4);

        InventoryController invCtrl = new InventoryController(inv);
        InventoryPage invPage = new InventoryPage(invCtrl, sc);
        User mgr = new StoreManager("M001", "Kirtesshwara Rao");

        ShoppingCart cart = new ShoppingCart(50);
        CartManager cartMgr = new CartManager(cart, inv.getAllItems());
        StaffUser cashier = new Cashier("C01", "Logerswara Sundralingam", "Counter 1");

        TaxCalculator taxCalc = new TaxCalculator(0.06);
        DiscountService discSvc = new DiscountService(10);
        discSvc.addPolicy(new MemberDiscount("MEMBER5", "5% Member Discount", 10.00, true, 0.05));
        discSvc.addPolicy(new PromoDiscount("SAVE5", "RM 5.00 Off Promo", 20.00, true, 5.00));

        TransactionSession[] sessions = new TransactionSession[50];
        int sessionCount = 0;

        Bill[] bills = new Bill[100];
        GroceryItem[][] billItems = new GroceryItem[100][];
        int[][] billQtys = new int[100][];
        String[] deductedIds = new String[100];
        int deductedCount = 0;
        int billCount = 0;

        PaymentGateway gateway = new SimulatedGateway(sc);
        PaymentFile payFile = new PaymentFile("payments.txt");

        boolean go = true;
        while (go) {
            System.out.println("\n==========================================");
            System.out.println("        GROCERY POS - PHASE 2 MENU");
            System.out.println("==========================================");
            System.out.println("1. Inventory Module (Kirtesshwara Rao)");
            System.out.println("2. Cart & Scanner Module (Logerswara Sundralingam)");
            System.out.println("3. Billing & Discounts Module (Lakshminarayanan)");
            System.out.println("4. Payment & Receipt Module (Mohamad Zulhelmi Bin Latiff)");
            System.out.println("0. Exit");
            System.out.print("Select option: ");

            String opt = sc.nextLine().trim();

            if (opt.equals("0")) {
                go = false;
                System.out.println("Exiting GroceryPOS_Phase2...");
            } else if (opt.equals("1")) {
                invPage.displayInventoryMenu(mgr);
                cartMgr = new CartManager(cart, inv.getAllItems());
            } else if (opt.equals("2")) {
                cartMgr = new CartManager(cart, inv.getAllItems());
                CartTestMain.runMenu(sc, cashier, cartMgr);
            } else if (opt.equals("3")) {
                if (sessionCount >= sessions.length || billCount >= bills.length) {
                    System.out.println("Session or bill storage is full.");
                    continue;
                }

                System.out.println("\n==========================================");
                System.out.println("  GROCERY POS - BILLING & DISCOUNTS");
                System.out.println("  Logged in as: Lakshminarayanan (Billing Operator)");
                System.out.println("==========================================");

                String sid = String.format("S%03d", sessionCount + 1);
                TransactionSession session = new TransactionSession(sid, 50);

                GroceryItem[] itemsUsed;
                int[] qtysUsed;

                if (!cart.isEmpty()) {
                    CartItem[] arr = cart.getItems();
                    int n = cart.getCount();
                    itemsUsed = new GroceryItem[n];
                    qtysUsed = new int[n];
                    for (int i = 0; i < n; i++) {
                        itemsUsed[i] = arr[i].getItem();
                        qtysUsed[i] = arr[i].getQty();
                        session.addItem(itemsUsed[i], qtysUsed[i]);
                    }
                } else {
                    GroceryItem a = inv.findItem("G001");
                    GroceryItem b = inv.findItem("G002");
                    itemsUsed = new GroceryItem[]{a, b};
                    qtysUsed = new int[]{2, 1};
                    session.addItem(a, 2);
                    session.addItem(b, 1);
                    System.out.println("Cart empty, using sample items.");
                }

                session.computeSubtotalAndTax(taxCalc);
                System.out.printf("Subtotal: RM %.2f | Tax: RM %.2f%n", session.getSubtotal(), session.getTaxAmount());

                System.out.print("Apply discount code (MEMBER5 / SAVE5 or blank): ");
                String code = sc.nextLine().trim();
                if (!code.isEmpty()) {
                    double res = session.applyDiscount(code, discSvc, taxCalc);
                    if (res < 0) {
                        if (res == -1.0) {
                            System.out.println("Discount not applied: invalid or inactive code.");
                        } else if (res == -2.0) {
                            System.out.println("Discount not applied: minimum spend not met.");
                        } else if (res == -3.0) {
                            System.out.println("Discount not applied: cart is empty.");
                        } else {
                            System.out.println("Discount not applied.");
                        }
                    } else {
                        System.out.printf("Discount applied: RM %.2f%n", res);
                    }
                }

                String bid = String.format("B%03d", billCount + 1);
                FinalizedBillRecord rec = session.finalizeBill(bid, taxCalc, discSvc);
                if (rec != null) {
                    sessions[sessionCount] = session;
                    sessionCount++;
                    session.printReceipt();

                    Bill payBill = new Bill(rec.getBillId(), rec.getDiscountAmount(), rec.getTaxAmount());
                    for (int i = 0; i < itemsUsed.length; i++) {
                        payBill.addItem(itemsUsed[i], qtysUsed[i]);
                    }

                    bills[billCount] = payBill;
                    billItems[billCount] = itemsUsed;
                    billQtys[billCount] = qtysUsed;
                    billCount++;

                    for (int i = 0; i < itemsUsed.length; i++) {
                        if (itemsUsed[i] != null) {
                            cart.removeItem(itemsUsed[i].getItemId());
                        }
                    }
                    System.out.println("Bill " + bid + " sent to Payment queue.");
                } else {
                    System.out.println("Failed to finalize bill.");
                }
            } else if (opt.equals("4")) {
                System.out.println("\n==========================================");
                System.out.println("  GROCERY POS - PAYMENT & RECEIPTS");
                System.out.println("  Logged in as: Mohamad Zulhelmi Bin Latiff (Payment Operator)");
                System.out.println("==========================================");

                if (billCount == 0) {
                    GroceryItem a = inv.findItem("G001");
                    GroceryItem b = inv.findItem("G002");
                    Bill sample = new Bill("B000", 0.00, 1.15);
                    sample.addItem(a, 2);
                    sample.addItem(b, 1);
                    bills[0] = sample;
                    billItems[0] = new GroceryItem[]{a, b};
                    billQtys[0] = new int[]{2, 1};
                    billCount = 1;
                }

                Bill[] active = new Bill[billCount];
                for (int i = 0; i < billCount; i++) {
                    active[i] = bills[i];
                }

                PaymentController payCtrl = new PaymentController(active, gateway, payFile);
                PaymentUI payUI = new PaymentUI(payCtrl, sc);
                payUI.showMenu();

                Bill[] updated = payCtrl.getBills();
                int limit = updated.length;
                if (limit > bills.length) {
                    limit = bills.length;
                }

                for (int i = 0; i < limit; i++) {
                    if (updated[i] == null) {
                        continue;
                    }
                    bills[i] = updated[i];
                    if (i >= billCount) {
                        billCount = i + 1;
                    }

                    if (updated[i].isPaid() && i < billItems.length && billItems[i] != null && billQtys[i] != null) {
                        String id = updated[i].getBillID();
                        boolean already = false;
                        for (int k = 0; k < deductedCount; k++) {
                            if (deductedIds[k] != null && deductedIds[k].equalsIgnoreCase(id)) {
                                already = true;
                                break;
                            }
                        }

                        if (!already) {
                            GroceryItem[] its = billItems[i];
                            int[] qs = billQtys[i];
                            for (int j = 0; j < its.length && j < qs.length; j++) {
                                if (its[j] != null) {
                                    GroceryItem stock = inv.findItem(its[j].getItemId());
                                    if (stock != null) {
                                        int left = stock.getStockQty() - qs[j];
                                        if (left < 0) {
                                            left = 0;
                                        }
                                        stock.setStockQty(left);
                                        inv.saveItem(stock);
                                    }
                                }
                            }
                            if (deductedCount < deductedIds.length) {
                                deductedIds[deductedCount] = id;
                                deductedCount++;
                            }
                        }
                    }
                }
            } else {
                System.out.println("Invalid option.");
            }
        }

        sc.close();
    }
}