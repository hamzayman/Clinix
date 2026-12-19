package hospital.gui;

import hospital.exception.HospitalException;
import hospital.model.User;
import hospital.model.Appointment.Appointment;
import hospital.service.AppointmentService;
import hospital.service.DoctorService;
import hospital.service.PatientService;
import hospital.security.Permission;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class AppointmentPanel extends JPanel {

    private final User user;
    private final AppointmentService service;
    private final PatientService patientService;
    private final DoctorService doctorService;

    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 12);
    private final JButton loadBtn = Theme.button("Load", Theme.PRIMARY);
    private final JButton bookBtn = Theme.button("Book", Theme.PRIMARY);
    private final JButton checkInBtn = Theme.button("Check In", Theme.ACCENT);
    private final JButton cancelBtn = Theme.button("Cancel", Theme.DANGER);
    private final JButton rescheduleBtn = Theme.button("Reschedule", Theme.CARD_LIGHT);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Date", "Start", "End", "Patient", "Doctor", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Appointment> shown = List.of();

    public AppointmentPanel(User user, AppointmentService service,
                            PatientService patientService,
                            DoctorService doctorService) {
        this.user = user;
        this.service = service;
        this.patientService = patientService;
        this.doctorService = doctorService;

        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.padding(20, 24, 20, 24));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(new JLabel("Date:"));
        top.add(dateField);
        top.add(loadBtn);
        top.add(bookBtn);
        top.add(checkInBtn);
        top.add(cancelBtn);
        top.add(rescheduleBtn);

        loadBtn.addActionListener(e -> refresh());
        bookBtn.addActionListener(e -> openBookDialog());
        checkInBtn.addActionListener(e -> checkIn());
        cancelBtn.addActionListener(e -> cancel());
        rescheduleBtn.addActionListener(e -> reschedule());

        // Only show buttons the user has permission for
        if (!user.hasPermission(Permission.BOOK_APPOINTMENT)) {
            bookBtn.setVisible(false);
            cancelBtn.setVisible(false);
            rescheduleBtn.setVisible(false);
        }
        if (!user.hasPermission(Permission.MANAGE_QUEUE)) {
            checkInBtn.setVisible(false);
        }

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(28);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();
    }

    private Appointment selected() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return shown.get(table.convertRowIndexToModel(row));
    }

    private void refresh() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            // Load all appointments for that date across all doctors
            // (we call getDoctorSchedule for each doctor or filter by appointment repo)
            // Simpler: use patientAppointments? We'll load via service helper
            // Here we assume the service can list by date via getDoctorSchedule per doctor
            // For simplicity, collect across doctors:
            shown = doctorService.searchDoctors(user, "").stream()
                    .flatMap(d -> {
                        try {
                            return service.getDoctorSchedule(user, d.getDoctorId(), date).stream();
                        } catch (HospitalException ex) {
                            return java.util.stream.Stream.empty();
                        }
                    })
                    .sorted((a, b) -> a.getStartTime().compareTo(b.getStartTime()))
                    .toList();

            model.setRowCount(0);
            for (Appointment a : shown) {
                model.addRow(new Object[]{
                        a.getAppointmentID(),
                        a.getDate(),
                        a.getStartTime(),
                        a.getEndTime(),
                        a.getPatientId(),
                        a.getDoctorId(),
                        a.getStatus().name()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openBookDialog() {
        AppointmentDialog dlg = new AppointmentDialog(
                SwingUtilities.getWindowAncestor(this),
                user, service, patientService, doctorService);
        dlg.setVisible(true);
        if (dlg.isSaved()) refresh();
    }

    private void checkIn() {
        Appointment a = selected();
        if (a == null) return;
        try {
            service.checkIn(user, a.getAppointmentID());
            refresh();
        } catch (HospitalException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Check-in error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancel() {
        Appointment a = selected();
        if (a == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "Cancel appointment " + a.getAppointmentID() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            service.cancelAppointment(user, a.getAppointmentID());
            refresh();
        } catch (HospitalException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Cancel error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reschedule() {
        Appointment a = selected();
        if (a == null) return;

        AppointmentDialog dlg = new AppointmentDialog(
                SwingUtilities.getWindowAncestor(this),
                user, service, patientService, doctorService);
        dlg.setVisible(true);
        if (dlg.isSaved()) refresh();
    }
}