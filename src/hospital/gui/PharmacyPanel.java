package hospital.gui;

import hospital.AppContext;
import hospital.exception.HospitalException;
import hospital.model.Consultation.Prescription;
import hospital.model.Consultation.PrescriptionItem;
import hospital.model.Consultation.Medication;
import hospital.model.User;
import hospital.util.IdGenerator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

// Pharmacy inventory and pending prescriptions screen
public class PharmacyPanel extends JPanel {
    private final User user;
    private final AppContext ctx;

    private final JPanel bannerSlot = new JPanel(new BorderLayout());
    private final DefaultTableModel medModel = new DefaultTableModel(
            new String[]{"ID", "Medication", "Category", "Stock", "Reorder Level", "Unit Price", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel rxModel = new DefaultTableModel(
            new String[]{"Prescription ID", "Patient", "Doctor", "Date", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable medTable = new JTable(medModel);
    private final JTable rxTable  = new JTable(rxModel);

    public PharmacyPanel(User user, AppContext ctx) {
        this.user = user;
        this.ctx = ctx;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.WORKSPACE_WHITE);
        setBorder(Theme.padding(22, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Pharmacy & Inventory");
        title.setFont(Theme.SECTION_HEADING);
        title.setForeground(Theme.INK_CHARCOAL);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);
        JButton addMedBtn   = Theme.toolbarButton("+ New Medication");
        JButton addStockBtn = Theme.toolbarButton("Add Stock");
        JButton dispenseBtn = Theme.ctaButton("Dispense Selected Rx");
        JButton rejectBtn   = Theme.deleteLink("Reject Rx");

        addMedBtn.addActionListener(e -> onNewMedication());
        addStockBtn.addActionListener(e -> onAddStock());
        dispenseBtn.addActionListener(e -> onDispense());
        rejectBtn.addActionListener(e -> onReject());

        actions.add(addMedBtn);
        actions.add(addStockBtn);
        actions.add(dispenseBtn);
        actions.add(rejectBtn);

        top.add(title, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);

        bannerSlot.setOpaque(false);
        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(bannerSlot, BorderLayout.SOUTH);

        Theme.styleTable(medTable);
        Theme.styleTable(rxTable);

        JScrollPane medScroll = new JScrollPane(medTable);
        medScroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.HAIRLINE));
        medScroll.getViewport().setBackground(Theme.WORKSPACE_WHITE);

        JScrollPane rxScroll = new JScrollPane(rxTable);
        rxScroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.HAIRLINE));
        rxScroll.getViewport().setBackground(Theme.WORKSPACE_WHITE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.WORKSPACE_WHITE);
        tabs.addTab("Inventory", medScroll);
        tabs.addTab("Pending Prescriptions", rxScroll);

        add(north, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        medModel.setRowCount(0);
        for (Medication m : ctx.medicationRepo().findAll()) {
            String status = m.isOutOfStock() ? "Out of Stock" : (m.isLowStock() ? "Low Stock" : "In Stock");
            medModel.addRow(new Object[]{
                    m.getMedicationId(), m.getName(), m.getCategory(),
                    m.getStock(), m.getReorderLevel(), String.format("EGP %.2f", m.getUnitPrice()), status
            });
        }

        rxModel.setRowCount(0);
        for (Prescription rx : ctx.prescriptionRepo().findPending()) {
            rxModel.addRow(new Object[]{
                    rx.getPrescriptionId(), rx.getPatientId(), rx.getDoctorId(), rx.getDate(), rx.getStatus().name()
            });
        }
    }

    private void onNewMedication() {
        JTextField name = new JTextField();
        JTextField cat  = new JTextField("Analgesic");
        JTextField stk  = new JTextField("50");
        JTextField reo  = new JTextField("15");
        JTextField prc  = new JTextField("10");
        JPanel p = new JPanel(new GridLayout(5, 2, 8, 8));
        p.add(new JLabel("Name")); p.add(name);
        p.add(new JLabel("Category")); p.add(cat);
        p.add(new JLabel("Initial Stock")); p.add(stk);
        p.add(new JLabel("Reorder Level")); p.add(reo);
        p.add(new JLabel("Unit Price (EGP)")); p.add(prc);
        if (JOptionPane.showConfirmDialog(this, p, "Add Medication", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String nextId = IdGenerator.next("MED", 1001, 4,
                    ctx.medicationRepo().findAll().stream().map(Medication::getMedicationId).toList());
            Medication m = new Medication(nextId, name.getText().trim(), cat.getText().trim(),
                    Integer.parseInt(stk.getText().trim()), Integer.parseInt(reo.getText().trim()),
                    Double.parseDouble(prc.getText().trim()));
            ctx.medicationRepo().save(m);
            showBanner(true, "Medication " + m.getName() + " added.");
            refresh();
        } catch (HospitalException | RuntimeException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onAddStock() {
        int row = medTable.getSelectedRow();
        if (row < 0) { showBanner(false, "Select a medication in Inventory first."); return; }
        String medId = String.valueOf(medModel.getValueAt(row, 0));
        String qtyStr = JOptionPane.showInputDialog(this, "Quantity to add for " + medId + ":", "20");
        if (qtyStr == null) return;
        try {
            ctx.pharmacyService().addStock(user, medId, Integer.parseInt(qtyStr.trim()));
            showBanner(true, "Stock updated for " + medId + ".");
            refresh();
        } catch (HospitalException | RuntimeException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onDispense() {
        int row = rxTable.getSelectedRow();
        if (row < 0) { showBanner(false, "Select a prescription in Pending Prescriptions first."); return; }
        String rxId = String.valueOf(rxModel.getValueAt(row, 0));
        Prescription rx = ctx.prescriptionRepo().findById(rxId);
        if (rx == null) return;
        Map<String, Integer> quantities = new LinkedHashMap<>();
        for (PrescriptionItem item : rx.getItems()) {
            if (item.getRemainingQuantity() > 0) quantities.put(item.getMedicationId(), item.getRemainingQuantity());
        }
        try {
            ctx.pharmacyService().dispense(user, rxId, quantities);
            showBanner(true, "Prescription " + rxId + " dispensed.");
            refresh();
        } catch (HospitalException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onReject() {
        int row = rxTable.getSelectedRow();
        if (row < 0) { showBanner(false, "Select a prescription first."); return; }
        String rxId = String.valueOf(rxModel.getValueAt(row, 0));
        String reason = JOptionPane.showInputDialog(this, "Reason for rejecting " + rxId + ":");
        if (reason == null) return;
        try {
            ctx.pharmacyService().rejectPrescription(user, rxId, reason);
            showBanner(true, "Prescription " + rxId + " rejected.");
            refresh();
        } catch (HospitalException ex) {
            showBanner(false, ex.getMessage());
        }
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
