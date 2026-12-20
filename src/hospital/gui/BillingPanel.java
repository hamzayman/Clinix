package hospital.gui;

import hospital.AppContext;
import hospital.exception.HospitalException;
import hospital.model.User;
import hospital.payment.Invoice;
import hospital.payment.Payment;
import hospital.service.BillingService.VisitCharges;
import hospital.validation.PaymentValidator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Billing, invoices, discounts, and payment recording
public class BillingPanel extends JPanel {
    private final User user;
    private final AppContext ctx;

    private final JPanel bannerSlot = new JPanel(new BorderLayout());
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Invoice ID", "Patient", "Date", "Total", "Paid", "Remaining", "State"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public BillingPanel(User user, AppContext ctx) {
        this.user = user;
        this.ctx = ctx;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.WORKSPACE_WHITE);
        setBorder(Theme.padding(22, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Invoices & Payments");
        title.setFont(Theme.SECTION_HEADING);
        title.setForeground(Theme.INK_CHARCOAL);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);
        JButton newBtn      = Theme.toolbarButton("+ Generate Invoice");
        JButton chargeBtn   = Theme.toolbarButton("Add Charge");
        JButton discountBtn = Theme.toolbarButton("Apply Discount");
        JButton payBtn      = Theme.ctaButton("Record Payment");

        newBtn.addActionListener(e -> onNewInvoice());
        chargeBtn.addActionListener(e -> onAddCharge());
        discountBtn.addActionListener(e -> onDiscount());
        payBtn.addActionListener(e -> onRecordPayment());

        actions.add(newBtn);
        actions.add(chargeBtn);
        actions.add(discountBtn);
        actions.add(payBtn);

        top.add(title, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);

        bannerSlot.setOpaque(false);
        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(bannerSlot, BorderLayout.SOUTH);

        Theme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.HAIRLINE));
        scroll.getViewport().setBackground(Theme.WORKSPACE_WHITE);

        add(north, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        model.setRowCount(0);
        for (Invoice inv : ctx.invoiceRepo().findAll()) {
            model.addRow(new Object[]{
                    inv.getInvoiceId(), inv.getPatientId(), inv.getDate(),
                    String.format("EGP %.2f", inv.getTotal()),
                    String.format("EGP %.2f", inv.getPaidAmount()),
                    String.format("EGP %.2f", inv.getRemainingBalance()),
                    inv.getState().name()
            });
        }
    }

    private void onNewInvoice() {
        JTextField pat = new JTextField("P-1001");
        JTextField fee = new JTextField("500");
        JTextField extra = new JTextField();
        JTextField extraPrice = new JTextField("0");
        JTextField med = new JTextField();
        JTextField medQty = new JTextField("1");
        JTextField medPrice = new JTextField("0");
        JTextField disc = new JTextField("0");
        JPanel p = new JPanel(new GridLayout(8, 2, 8, 8));
        p.add(new JLabel("Patient ID")); p.add(pat);
        p.add(new JLabel("Consultation Fee (EGP)")); p.add(fee);
        p.add(new JLabel("Extra service (optional)")); p.add(extra);
        p.add(new JLabel("Extra service price (EGP)")); p.add(extraPrice);
        p.add(new JLabel("Medication (optional)")); p.add(med);
        p.add(new JLabel("Medication quantity")); p.add(medQty);
        p.add(new JLabel("Medication unit price (EGP)")); p.add(medPrice);
        p.add(new JLabel("Discount (EGP)")); p.add(disc);
        if (JOptionPane.showConfirmDialog(this, p, "Generate Invoice", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            VisitCharges visit = new VisitCharges(number(fee), extra.getText(), number(extraPrice),
                    med.getText(), whole(medQty), number(medPrice), number(disc));
            Invoice inv = ctx.billingService().generateInvoice(user, pat.getText().trim(), visit);
            showBanner(true, "Invoice " + inv.getInvoiceId() + " generated.");
            refresh();
        } catch (HospitalException | RuntimeException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    // blank field counts as zero
    private static double number(JTextField f) {
        String t = f.getText().trim();
        return t.isEmpty() ? 0 : Double.parseDouble(t);
    }

    private static int whole(JTextField f) {
        String t = f.getText().trim();
        return t.isEmpty() ? 0 : Integer.parseInt(t);
    }

    private void onAddCharge() {
        String id = selectedId();
        if (id == null) return;
        JTextField desc = new JTextField("ECG");
        JTextField qty  = new JTextField("1");
        JTextField prc  = new JTextField("250");
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.add(new JLabel("Description")); p.add(desc);
        p.add(new JLabel("Quantity")); p.add(qty);
        p.add(new JLabel("Unit Price (EGP)")); p.add(prc);
        if (JOptionPane.showConfirmDialog(this, p, "Add Charge to " + id, JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            ctx.billingService().addCharge(user, id, desc.getText().trim(),
                    Integer.parseInt(qty.getText().trim()), Double.parseDouble(prc.getText().trim()));
            showBanner(true, "Charge added to " + id + ".");
            refresh();
        } catch (HospitalException | RuntimeException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onDiscount() {
        String id = selectedId();
        if (id == null) return;
        String val = JOptionPane.showInputDialog(this, "Discount amount (EGP) for " + id + ":", "50");
        if (val == null) return;
        try {
            ctx.billingService().applyDiscount(user, id, Double.parseDouble(val.trim()));
            showBanner(true, "Discount applied to " + id + ".");
            refresh();
        } catch (HospitalException | RuntimeException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onRecordPayment() {
        String id = selectedId();
        if (id == null) return;
        JTextField amt = new JTextField("200");
        JComboBox<String> method = new JComboBox<>(PaymentValidator.METHODS.toArray(new String[0]));
        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));
        p.add(new JLabel("Amount (EGP)")); p.add(amt);
        p.add(new JLabel("Method")); p.add(method);
        if (JOptionPane.showConfirmDialog(this, p, "Record Payment for " + id, JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            Payment pay = ctx.billingService().recordPayment(user, id,
                    Double.parseDouble(amt.getText().trim()), String.valueOf(method.getSelectedItem()));
            showBanner(true, "Payment " + pay.getPaymentId() + " recorded (EGP " + pay.getAmount() + ").");
            refresh();
        } catch (HospitalException | RuntimeException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private String selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) { showBanner(false, "Select an invoice first."); return null; }
        return String.valueOf(model.getValueAt(row, 0));
    }

    private void showBanner(boolean success, String msg) {
        bannerSlot.removeAll();
        bannerSlot.add(success
                ? Theme.mintBanner(msg, () -> bannerSlot.removeAll())
                : Theme.creamBanner(msg, null, null), BorderLayout.CENTER);
        bannerSlot.revalidate();
        bannerSlot.repaint();
    }
}