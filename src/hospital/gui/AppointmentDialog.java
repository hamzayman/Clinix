package hospital.gui;

import hospital.exception.HospitalException;
import hospital.model.Doctor;
import hospital.model.Patient;
import hospital.model.User;
import hospital.service.AppointmentService;
import hospital.service.DoctorService;
import hospital.service.PatientService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDialog extends JDialog {

    private final User user;
    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DoctorService doctorService;

    private final JComboBox<Patient> patientBox = new JComboBox<>();
    private final JComboBox<Doctor> doctorBox = new JComboBox<>();
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 12);
    private final JComboBox<String> timeBox = new JComboBox<>();
    private final JButton refreshSlots = Theme.button("Refresh slots", Theme.MUTED);

    private boolean saved = false;

    public AppointmentDialog(Window owner, User user,
                             AppointmentService appointmentService,
                             PatientService patientService,
                             DoctorService doctorService) {
        super(owner, "Book Appointment", ModalityType.APPLICATION_MODAL);
        this.user = user;
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.doctorService = doctorService;

        // Load patients & doctors
        try {
            for (Patient p : patientService.searchPatients(user, "")) patientBox.addItem(p);
            for (Doctor d : doctorService.searchDoctors(user, "")) doctorBox.addItem(d);
        } catch (HospitalException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        patientBox.setRenderer((list, value, idx, sel, foc) -> new JLabel(
                value == null ? "" : value.getPatientId() + " - " + value.getName()));
        doctorBox.setRenderer((list, value, idx, sel, foc) -> new JLabel(
                value == null ? "" : value.getDoctorId() + " - " + value.getName()));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(Theme.padding(20, 20, 10, 20));
        form.add(new JLabel("Patient"));
        form.add(patientBox);
        form.add(new JLabel("Doctor"));
        form.add(doctorBox);
        form.add(new JLabel("Date (yyyy-MM-dd)"));
        form.add(dateField);
        form.add(new JLabel("Available time"));
        form.add(timeBox);

        doctorBox.addActionListener(e -> loadSlots());
        refreshSlots.addActionListener(e -> loadSlots());
        dateField.addActionListener(e -> loadSlots());

        JButton save = Theme.button("Book", Theme.PRIMARY);
        JButton cancel = Theme.button("Cancel", Theme.MUTED);
        save.addActionListener(e -> save());
        cancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(refreshSlots);
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
        loadSlots();
    }

    public boolean isSaved() { return saved; }

    private void loadSlots() {
        timeBox.removeAllItems();
        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        if (doctor == null) return;

        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            List<LocalTime> slots = new ArrayList<>();
            int duration = doctor.getAppointmentDuration();

            // Generate slots from each working shift
            for (hospital.model.WorkingSchedule s : doctor.getWorkingSchedule()) {
                if (!s.worksOn(date.getDayOfWeek())) continue;
                LocalTime t = s.getStartTime();
                while (s.canFit(t, duration)) {
                    slots.add(t);
                    t = t.plusMinutes(duration);
                }
            }

            // Remove slots already booked with this doctor on this date
            List<hospital.model.Appointment.Appointment> existing =
                    appointmentService.getDoctorSchedule(user, doctor.getDoctorId(), date);

            slots.removeIf(slot -> existing.stream().anyMatch(a -> {
                String st = a.getStatus().name();
                if (st.equals("CANCELLED") || st.equals("NO_SHOW")) return false;
                return a.getStartTime().equals(slot);
            }));

            for (LocalTime s : slots) timeBox.addItem(s.toString());
        } catch (Exception ex) {
            // ignore invalid date
        }
    }

    private void save() {
        Patient patient = (Patient) patientBox.getSelectedItem();
        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        if (patient == null || doctor == null) {
            JOptionPane.showMessageDialog(this, "Select patient and doctor.");
            return;
        }

        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            String timeStr = (String) timeBox.getSelectedItem();
            if (timeStr == null) {
                JOptionPane.showMessageDialog(this, "No slot selected.");
                return;
            }
            LocalTime time = LocalTime.parse(timeStr);

            appointmentService.bookAppointment(user, patient.getPatientId(),
                    doctor.getDoctorId(), date, time);
            saved = true;
            dispose();
        } catch (HospitalException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Booking error", JOptionPane.ERROR_MESSAGE);
        }
    }
}