package hospital.gui;

import hospital.AppContext;
import hospital.exception.HospitalException;
import hospital.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Map;

// Operational and financial reports screen
public class ReportsPanel extends JPanel {
    private final User user;
    private final AppContext ctx;

    private final JTextField fromField = new JTextField(LocalDate.now().minusDays(6).toString(), 10);
    private final JTextField toField   = new JTextField(LocalDate.now().toString(), 10);
    private final JLabel revenueVal    = new JLabel("EGP 0.00");
    private final JLabel cancelVal     = new JLabel("0");
    private final JLabel lowStockVal   = new JLabel("0");

    private final DefaultTableModel weekModel = new DefaultTableModel(
            new String[]{"Day of Week", "Appointments"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public ReportsPanel(User user, AppContext ctx) {
        this.user = user;
        this.ctx = ctx;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.WORKSPACE_WHITE);
        setBorder(Theme.padding(22, 28, 22, 28));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);
        Theme.styleInput(fromField);
        Theme.styleInput(toField);
        JButton runBtn = Theme.ctaButton("Run Report");
        runBtn.addActionListener(e -> load());
        filterBar.add(Theme.microLabel("FROM")); filterBar.add(fromField);
        filterBar.add(Theme.microLabel("TO"));   filterBar.add(toField);
        filterBar.add(runBtn);

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        cards.add(metricCard("REVENUE IN RANGE", revenueVal));
        cards.add(metricCard("CANCELLATIONS IN RANGE", cancelVal));
        cards.add(metricCard("LOW-STOCK MEDICATIONS", lowStockVal));

        JPanel north = new JPanel(new BorderLayout(0, 14));
        north.setOpaque(false);
        north.add(filterBar, BorderLayout.NORTH);
        north.add(cards, BorderLayout.SOUTH);

        JTable table = new JTable(weekModel);
        Theme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.HAIRLINE));
        scroll.getViewport().setBackground(Theme.WORKSPACE_WHITE);

        add(north, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        load();
    }

    private void load() {
        try {
            LocalDate from = LocalDate.parse(fromField.getText().trim());
            LocalDate to   = LocalDate.parse(toField.getText().trim());
            revenueVal.setText(String.format("EGP %.2f", ctx.reportService().getRevenue(user, from, to)));
            try {
                cancelVal.setText(String.valueOf(ctx.reportService().getCancellationCount(user, from, to)));
            } catch (HospitalException e) {
                cancelVal.setText("N/A");
            }
            lowStockVal.setText(String.valueOf(ctx.medicationRepo().findLowStock().size()));

            weekModel.setRowCount(0);
            try {
                Map<DayOfWeek, Integer> map = ctx.reportService().getAppointmentsPerDay(user, from);
                map.forEach((d, c) -> weekModel.addRow(new Object[]{d.name(), c}));
            } catch (HospitalException ignored) { }
        } catch (HospitalException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Report Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JPanel metricCard(String title, JLabel val) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Theme.SIDEBAR_MIST);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.HAIRLINE),
                Theme.padding(14, 16, 14, 16)));
        val.setFont(Theme.MODULE_TITLE);
        val.setForeground(Theme.INK_CHARCOAL);
        p.add(Theme.microLabel(title), BorderLayout.NORTH);
        p.add(val, BorderLayout.CENTER);
        return p;
    }
}
