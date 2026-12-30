package grocerypos.billing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

/**
 * BillingFrame GUI for Grocery POS (billing-gui branch).
 * Pure Swing layout: paste into Source tab and run directly.
 */
public class BillingFrame extends JFrame {

    private static final double DEFAULT_TAX_RATE = 0.06; // 6% SST placeholder

    // Input controls
    private JTextField txtItemCode;
    private JTextField txtUnitPrice;
    private JTextField txtQty;
    private JButton btnAddItem;
    private JButton btnRemoveItem;

    // Cart table
    private JTable tblCart;
    private DefaultTableModel cartModel;

    // Discount controls
    private JComboBox<String> cmbDiscount;
    private JTextField txtDiscountCode;
    private JButton btnApplyDiscount;
    private double currentDiscountAmount = 0.0;

    // Summary labels
    private JLabel lblSubtotal;
    private JLabel lblDiscount;
    private JLabel lblTax;
    private JLabel lblTotal;

    // Action buttons
    private JButton btnClear;
    private JButton btnCheckout;

    public BillingFrame() {
        setTitle("Grocery POS - Billing");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(940, 600);
        setMinimumSize(new Dimension(820, 500));
        setLocationRelativeTo(null);

        buildUI();
        wireEvents();
        recalculateTotals();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        // --- TOP PANEL: Item Entry ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        topPanel.setBorder(new TitledBorder("Add Item to Cart"));

        txtItemCode = new JTextField(14);
        txtUnitPrice = new JTextField(7);
        txtQty = new JTextField("1", 4);
        btnAddItem = new JButton("Add Item");
        btnRemoveItem = new JButton("Remove Selected");

        topPanel.add(new JLabel("Item Name / Code:"));
        topPanel.add(txtItemCode);
        topPanel.add(new JLabel("Unit Price (RM):"));
        topPanel.add(txtUnitPrice);
        topPanel.add(new JLabel("Qty:"));
        topPanel.add(txtQty);
        topPanel.add(btnAddItem);
        topPanel.add(btnRemoveItem);

        root.add(topPanel, BorderLayout.NORTH);

        // --- CENTER PANEL: Cart Table ---
        String[] columns = {"Item", "Unit Price (RM)", "Qty", "Subtotal (RM)"};
        cartModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblCart = new JTable(cartModel);
        tblCart.setRowHeight(24);
        tblCart.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblCart.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(tblCart);
        scrollPane.setBorder(new TitledBorder("Cart Line Items"));
        root.add(scrollPane, BorderLayout.CENTER);

        // --- RIGHT PANEL: Discount Options ---
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setPreferredSize(new Dimension(250, 0));
        rightPanel.setBorder(new TitledBorder("Discount Options"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        gbc.gridy = 0;
        rightPanel.add(new JLabel("Discount Type:"), gbc);

        gbc.gridy = 1;
        cmbDiscount = new JComboBox<>(new String[]{"None", "Member (10%)", "Promo (RM 5.00)"});
        rightPanel.add(cmbDiscount, gbc);

        gbc.gridy = 2;
        rightPanel.add(new JLabel("Member / Promo ID:"), gbc);

        gbc.gridy = 3;
        txtDiscountCode = new JTextField();
        rightPanel.add(txtDiscountCode, gbc);

        gbc.gridy = 4;
        btnApplyDiscount = new JButton("Apply Discount");
        rightPanel.add(btnApplyDiscount, gbc);

        // Push controls to the top of the right panel
        gbc.gridy = 5;
        gbc.weighty = 1.0;
        rightPanel.add(new JPanel(), gbc);

        root.add(rightPanel, BorderLayout.EAST);

        // --- BOTTOM PANEL: Totals & Actions ---
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder("Bill Summary"),
                new EmptyBorder(6, 10, 6, 10)
        ));

        JPanel totalsGrid = new JPanel(new GridBagLayout());
        GridBagConstraints tg = new GridBagConstraints();
        tg.insets = new Insets(2, 10, 2, 10);
        tg.anchor = GridBagConstraints.EAST;

        lblSubtotal = new JLabel("RM 0.00");
        lblDiscount = new JLabel("RM 0.00");
        lblTax = new JLabel("RM 0.00");
        lblTotal = new JLabel("RM 0.00");
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));
        lblTotal.setForeground(new Color(0, 110, 60));

        JLabel totalCaption = new JLabel("Total:");
        totalCaption.setFont(totalCaption.getFont().deriveFont(Font.BOLD, 16f));

        tg.gridx = 0; tg.gridy = 0; totalsGrid.add(new JLabel("Subtotal:"), tg);
        tg.gridx = 1; tg.gridy = 0; totalsGrid.add(lblSubtotal, tg);

        tg.gridx = 0; tg.gridy = 1; totalsGrid.add(new JLabel("Discount:"), tg);
        tg.gridx = 1; tg.gridy = 1; totalsGrid.add(lblDiscount, tg);

        tg.gridx = 0; tg.gridy = 2; totalsGrid.add(new JLabel("Tax (6%):"), tg);
        tg.gridx = 1; tg.gridy = 2; totalsGrid.add(lblTax, tg);

        tg.gridx = 0; tg.gridy = 3; totalsGrid.add(totalCaption, tg);
        tg.gridx = 1; tg.gridy = 3; totalsGrid.add(lblTotal, tg);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnClear = new JButton("Clear Cart");
        btnCheckout = new JButton("Checkout / Finalize");
        btnCheckout.setFont(btnCheckout.getFont().deriveFont(Font.BOLD));
        actionsPanel.add(btnClear);
        actionsPanel.add(btnCheckout);

        bottomPanel.add(totalsGrid, BorderLayout.WEST);
        bottomPanel.add(actionsPanel, BorderLayout.EAST);

        root.add(bottomPanel, BorderLayout.SOUTH);
    }

    private void wireEvents() {
        btnAddItem.addActionListener(e -> addItem());
        btnRemoveItem.addActionListener(e -> removeSelectedItem());
        btnApplyDiscount.addActionListener(e -> applyDiscount());
        btnClear.addActionListener(e -> clearCart());
        btnCheckout.addActionListener(e -> checkout());
    }

    private void addItem() {
        String name = txtItemCode.getText().trim();
        String priceText = txtUnitPrice.getText().trim();
        String qtyText = txtQty.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter an item name or code.", "Missing Item", JOptionPane.WARNING_MESSAGE);
            txtItemCode.requestFocus();
            return;
        }

        double unitPrice;
        int qty;
        try {
            unitPrice = Double.parseDouble(priceText);
            if (unitPrice < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid unit price.", "Invalid Price", JOptionPane.WARNING_MESSAGE);
            txtUnitPrice.requestFocus();
            return;
        }

        try {
            qty = Integer.parseInt(qtyText);
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a positive whole number.", "Invalid Qty", JOptionPane.WARNING_MESSAGE);
            txtQty.requestFocus();
            return;
        }

        double lineSubtotal = unitPrice * qty;
        cartModel.addRow(new Object[]{
            name,
            String.format("%.2f", unitPrice),
            qty,
            String.format("%.2f", lineSubtotal)
        });

        txtItemCode.setText("");
        txtUnitPrice.setText("");
        txtQty.setText("1");
        txtItemCode.requestFocus();

        recalculateTotals();
    }

    private void removeSelectedItem() {
        int selectedRow = tblCart.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an item row to remove.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        cartModel.removeRow(selectedRow);
        recalculateTotals();
    }

    private void applyDiscount() {
        double subtotal = computeSubtotal();
        String selected = (String) cmbDiscount.getSelectedItem();

        if ("Member (10%)".equals(selected)) {
            currentDiscountAmount = subtotal * 0.10;
        } else if ("Promo (RM 5.00)".equals(selected)) {
            currentDiscountAmount = Math.min(5.00, subtotal);
        } else {
            currentDiscountAmount = 0.0;
        }

        recalculateTotals();
    }

    private void clearCart() {
        cartModel.setRowCount(0);
        currentDiscountAmount = 0.0;
        cmbDiscount.setSelectedIndex(0);
        txtDiscountCode.setText("");
        recalculateTotals();
    }

    private void checkout() {
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Cart is empty.", "Checkout", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String summary = String.format(
                "Subtotal: %s\nDiscount: %s\nTax: %s\nTotal: %s\n\nFinalize this bill?",
                lblSubtotal.getText(), lblDiscount.getText(), lblTax.getText(), lblTotal.getText()
        );

        int confirm = JOptionPane.showConfirmDialog(this, summary, "Confirm Checkout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            // TODO: Wire to TransactionSession / FinalizedBillRecord here
            JOptionPane.showMessageDialog(this, "Bill finalized successfully!", "Checkout Complete", JOptionPane.INFORMATION_MESSAGE);
            clearCart();
        }
    }

    private double computeSubtotal() {
        double sum = 0.0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            sum += Double.parseDouble(cartModel.getValueAt(i, 3).toString());
        }
        return sum;
    }

    private void recalculateTotals() {
        double subtotal = computeSubtotal();
        if (currentDiscountAmount > subtotal) {
            currentDiscountAmount = subtotal;
        }
        double afterDiscount = subtotal - currentDiscountAmount;
        double tax = afterDiscount * DEFAULT_TAX_RATE;
        double total = afterDiscount + tax;

        lblSubtotal.setText(String.format("RM %.2f", subtotal));
        lblDiscount.setText(String.format("RM %.2f", currentDiscountAmount));
        lblTax.setText(String.format("RM %.2f", tax));
        lblTotal.setText(String.format("RM %.2f", total));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BillingFrame().setVisible(true));
    }
}