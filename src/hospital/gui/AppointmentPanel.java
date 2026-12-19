package hospital.gui;

import hospital.AppContext;
import hospital.exception.HospitalException;
import hospital.model.Appointment.Appointment;
import hospital.model.Queue.QueuePriority;
import hospital.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// Appointments scheduling, rescheduling, cancellation, and check-in
public class AppointmentPanel extends JPanel {
    private final User user;
    private final AppContext ctx;

    private final JPanel bannerSlot = new JPanel(new BorderLayout());
    private final JTextField dateFilter = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Patient", "Doctor", "Date", "Time", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public AppointmentPanel(User user, AppContext ctx) {
        this.user = user;
        this.ctx = ctx;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.WORKSPACE_WHITE);
        setBorder(Theme.padding(22, 28, 22, 28));

        // Top toolbar
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        Theme.styleInput(dateFilter);
        JButton filterBtn = Theme.toolbarButton("Filter Date");
        JButton allBtn    = Theme.toolbarButton("Show All");
        filterBtn.addActionListener(e -> refresh(true));
        allBtn.addActionListener(e -> refresh(false));
        left.add(Theme.microLabel("DATE (YYYY-MM-DD)"));
        left.add(dateFilter);
        left.add(filterBtn);
        left.add(allBtn);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        right.setOpaque(false);
        JButton bookBtn    = Theme.ctaButton("+ Book");
        JButton checkInBtn = Theme.toolbarButton("Check In");
        JButton reschedBtn = Theme.toolbarButton("Reschedule");
        JButton cancelBtn  = Theme.deleteLink("Cancel");

        bookBtn.addActionListener(e -> onBook());
        checkInBtn.addActionListener(e -> onCheckIn());
        reschedBtn.addActionListener(e -> onReschedule());
        cancelBtn.addActionListener(e -> onCancel());

        right.add(bookBtn);
        right.add(checkInBtn);
        right.add(reschedBtn);
        right.add(cancelBtn);

        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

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
        refresh(false);
    }

    private void refresh(boolean filterByDate) {
        model.setRowCount(0);
        List<Appointment> all = ctx.appointmentRepo().findAll();
        LocalDate target = null;
        if (filterByDate) {
            try { target = LocalDate.parse(dateFilter.getText().trim()); }
            catch (Exception e) { showWarning("Enter date as YYYY-MM-DD."); return; }
        }
        for (Appointment a : all) {
            if (target != null && !a.getDate().equals(target)) continue;
            model.addRow(new Object[]{
                    a.getAppointmentID(), a.getPatientId(), a.getDoctorId(),
                    a.getDate(), a.getStartTime() + " - " + a.getEndTime(), a.getStatus().name()
            });
        }
    }

    private void onBook() {
        JTextField pat = new JTextField("P-1001");
        JTextField doc = new JTextField("D-1001");
        JTextField dt  = new JTextField(LocalDate.now().toString());
        JTextField tm  = new JTextField("09:00");
        JPanel form = formPanel(new String[]{"Patient ID", "Doctor ID", "Date (YYYY-MM-DD)", "Start (HH:MM)"},
                new JTextField[]{pat, doc, dt, tm});
        if (JOptionPane.showConfirmDialog(this, form, "Book Appointment", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            Appointment a = ctx.appointmentService().bookAppointment(
                    user, pat.getText().trim(), doc.getText().trim(),
                    LocalDate.parse(dt.getText().trim()), LocalTime.parse(tm.getText().trim()));
            showSuccess("Appointment " + a.getAppointmentID() + " booked.");
            refresh(false);
        } catch (HospitalException | RuntimeException ex) {
            showWarning(ex.getMessage());
        }
    }

    private void onCheckIn() {
        String id = selectedId();
        if (id == null) return;
        QueuePriority[] opts = QueuePriority.values();
        QueuePriority p = (QueuePriority) JOptionPane.showInputDialog(this, "Select Priority:",
                "Check In Patient", JOptionPane.PLAIN_MESSAGE, null, opts, QueuePriority.NORMAL);
        if (p == null) return;
        try {
            var entry = ctx.queueService().checkIn(user, id, p);
            showSuccess("Checked in. Queue token: " + entry.getToken());
            refresh(false);
        } catch (HospitalException ex) {
            showWarning(ex.getMessage());
        }
    }

    private void onReschedule() {
        String id = selectedId();
        if (id == null) return;
        JTextField dt = new JTextField(LocalDate.now().toString());
        JTextField tm = new JTextField("10:00");
        JPanel form = formPanel(new String[]{"New Date (YYYY-MM-DD)", "New Start (HH:MM)"}, new JTextField[]{dt, tm});
        if (JOptionPane.showConfirmDialog(this, form, "Reschedule " + id, JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            Appointment a = ctx.appointmentService().reschedule(user, id,
                    LocalDate.parse(dt.getText().trim()), LocalTime.parse(tm.getText().trim()));
            showSuccess("Rescheduled as " + a.getAppointmentID() + ".");
            refresh(false);
        } catch (HospitalException | RuntimeException ex) {
            showWarning(ex.getMessage());
        }
    }

    private void onCancel() {
        String id = selectedId();
        if (id == null) return;
        if (JOptionPane.showConfirmDialog(this, "Cancel appointment " + id + "?",
                "Confirm Cancel", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            ctx.appointmentService().cancelAppointment(user, id);
            showSuccess("Appointment " + id + " cancelled.");
            refresh(false);
        } catch (HospitalException ex) {
            showWarning(ex.getMessage());
        }
    }

    private String selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) { showWarning("Select an appointment first."); return null; }
        return String.valueOf(model.getValueAt(row, 0));
    }

    private void showSuccess(String msg) {
        bannerSlot.removeAll();
        bannerSlot.add(Theme.mintBanner(msg, () -> bannerSlot.removeAll()), BorderLayout.CENTER);
        bannerSlot.revalidate();
        bannerSlot.repaint();
    }

    private void showWarning(String msg) {
        bannerSlot.removeAll();
        bannerSlot.add(Theme.creamBanner(msg, null, null), BorderLayout.CENTER);
        bannerSlot.revalidate();
        bannerSlot.repaint();
    }

    private JPanel formPanel(String[] labels, JTextField[] fields) {
        JPanel p = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        for (int i = 0; i < labels.length; i++) {
            p.add(new JLabel(labels[i]));
            p.add(fields[i]);
        }
        return p;
    }
}
