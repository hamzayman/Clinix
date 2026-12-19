package hospital.gui;

import hospital.exception.HospitalException;
import hospital.model.*;
import hospital.service.DoctorService;

import javax.swing.*;
import java.awt.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDialog extends JDialog {
    private final User user;
    private final DoctorService service;
    private final Doctor existing;

    private final JTextField name = new JTextField(20);
    private final JTextField phone = new JTextField(20);
    private final JTextField address = new JTextField(20);
    private final JTextField dob = new JTextField(20);
    private final JTextField specialty = new JTextField(20);
    private final JTextField fee = new JTextField(20);
    private final JTextField duration = new JTextField(20);

    private final JComboBox<DayOfWeek> day =
            new JComboBox<>(DayOfWeek.values());
    private final JTextField start = new JTextField("09:00", 8);
    private final JTextField end = new JTextField("17:00", 8);

    private final List<WorkingSchedule> shifts = new ArrayList<>();
    private final DefaultListModel<String> shiftModel = new DefaultListModel<>();

    public DoctorDialog(Window owner, User user,
                        DoctorService service, Doctor existing) {
        super(owner, existing == null ? "Add Doctor" : "Edit Doctor",
                ModalityType.APPLICATION_MODAL);

        this.user = user;
        this.service = service;
        this.existing = existing;

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(Theme.padding(20, 20, 10, 20));

        field(form, "Full name", name);
        field(form, "Phone", phone);
        field(form, "Address", address);
        field(form, "Date of birth (yyyy-MM-dd)", dob);
        field(form, "Specialty", specialty);
        field(form, "Consultation fee", fee);
        field(form, "Appointment duration (min)", duration);

        if (existing != null) {
            name.setText(existing.getName());
            phone.setText(existing.getPhone());
            address.setText(existing.getAddress());
            dob.setText(existing.getDateOfBirth().toString());
            specialty.setText(existing.getSpecialty());
            fee.setText(String.valueOf(existing.getConsultationFee()));
            duration.setText(String.valueOf(existing.getAppointmentDuration()));

            for (WorkingSchedule shift : existing.getWorkingSchedule()) {
                addShift(shift);
            }
        }

        JPanel shiftInput = new JPanel(new FlowLayout());
        shiftInput.add(day);
        shiftInput.add(start);
        shiftInput.add(new JLabel("to"));
        shiftInput.add(end);

        JButton addShift = Theme.button("Add Shift", Theme.PRIMARY);
        addShift.addActionListener(e -> {
            try {
                addShift(new WorkingSchedule(
                        (DayOfWeek) day.getSelectedItem(),
                        LocalTime.parse(start.getText().trim()),
                        LocalTime.parse(end.getText().trim())));
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Use time format HH:mm.");
            }
        });
        shiftInput.add(addShift);

        JList<String> shiftList = new JList<>(shiftModel);
        JButton remove = new JButton("Remove Shift");
        remove.addActionListener(e -> {
            int i = shiftList.getSelectedIndex();
            if (i >= 0) {
                shifts.remove(i);
                shiftModel.remove(i);
            }
        });

        JPanel schedule = new JPanel(new BorderLayout());
        schedule.add(shiftInput, BorderLayout.NORTH);
        schedule.add(new JScrollPane(shiftList), BorderLayout.CENTER);
        schedule.add(remove, BorderLayout.SOUTH);

        JButton save = Theme.button("Save", Theme.PRIMARY);
        JButton cancel = Theme.button("Cancel", Theme.MUTED);
        save.addActionListener(e -> save());
        cancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(schedule, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setSize(620, 650);
        setLocationRelativeTo(owner);
    }

    private void field(JPanel form, String label, JTextField input) {
        form.add(new JLabel(label));
        form.add(input);
    }

    private void addShift(WorkingSchedule shift) {
        shifts.add(shift);
        shiftModel.addElement(shift.getDayOfWeek() + "  "
                + shift.getStartTime() + " – " + shift.getEndTime());
    }

    private void save() {
        try {
            LocalDate birth = LocalDate.parse(dob.getText().trim());
            double amount = Double.parseDouble(fee.getText().trim());
            int minutes = Integer.parseInt(duration.getText().trim());

            if (existing == null) {
                service.addDoctor(user, name.getText(), phone.getText(),      // CHANGED (was registerDoctor)
                        address.getText(), birth, specialty.getText(),
                        amount, minutes, shifts);
            } else {
                Doctor updated = new Doctor(existing.getDoctorId(),
                        name.getText().trim(), phone.getText().trim(),
                        address.getText().trim(), birth,
                        specialty.getText().trim(), amount, minutes);

                updated.setActive(existing.isActive());
                updated.setWorkingSchedule(shifts);
                service.updateDoctor(user, updated);
            }
            dispose();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Check the date, fee and duration.");
        } catch (HospitalException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}