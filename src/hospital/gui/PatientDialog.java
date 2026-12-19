package hospital.gui;

import hospital.exception.HospitalException;
import hospital.exception.InvalidInputException;
import hospital.model.Patient;
import hospital.model.User;
import hospital.service.PatientService;
import hospital.validation.PatientValidator;
import hospital.validation.ValidationResult;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Add / edit form with an error message under each field. Pass an existing patient to edit it. */
public class PatientDialog extends JDialog {
    private final User user;
    private final PatientService service;
    private final Patient existing;
    private final PatientValidator validator = new PatientValidator();

    private final JTextField name = new JTextField(22);
    private final JTextField phone = new JTextField(22);
    private final JTextField address = new JTextField(22);
    private final JTextField dob = new JTextField(22);
    private final JTextField emergency = new JTextField(22);
    private final Map<String, JLabel> errorLabels = new LinkedHashMap<>();
    private Patient saved;

    public PatientDialog(Window owner, User user, PatientService service, Patient existing) {
        super(owner, existing == null ? "Register New Patient" : "Edit Patient " + existing.getPatientId(),
                ModalityType.APPLICATION_MODAL);
        this.user = user;
        this.service = service;
        this.existing = existing;

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));
        int row = 0;
        row = addField(form, row, "Full name", name, PatientValidator.NAME);
        row = addField(form, row, "Phone (01XXXXXXXXX)", phone, PatientValidator.PHONE);
        row = addField(form, row, "Address", address, PatientValidator.ADDRESS);
        row = addField(form, row, "Date of birth (yyyy-MM-dd)", dob, PatientValidator.DOB);
        addField(form, row, "Emergency contact (01XXXXXXXXX)", emergency, PatientValidator.EMERGENCY);

        if (existing != null) {
            name.setText(existing.getName());
            phone.setText(existing.getPhone());
            address.setText(existing.getAddress());
            dob.setText(existing.getDateOfBirth().toString());
            emergency.setText(existing.getEmergencyContact());
        }

        JButton save = Theme.button("Save", Theme.PRIMARY);
        JButton cancel = Theme.button("Cancel", Theme.MUTED);
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(save);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** The patient that was saved, or null if the dialog was cancelled. */
    public Patient getSavedPatient() { return saved; }

    private int addField(JPanel form, int row, String labelText, JTextField field, String key) {
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.BODY.deriveFont(Font.BOLD));
        label.setLabelFor(field);
        field.getAccessibleContext().setAccessibleName(labelText);
        JLabel err = new JLabel(" ");
        err.setForeground(Theme.DANGER);
        err.setFont(Theme.BODY.deriveFont(11f));
        errorLabels.put(key, err);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.anchor = GridBagConstraints.WEST;
        c.gridy = row++;     c.insets = new Insets(4, 0, 2, 0); form.add(label, c);
        c.gridy = row++;     c.insets = new Insets(0, 0, 0, 0); form.add(field, c);
        c.gridy = row++;     c.insets = new Insets(0, 0, 4, 0); form.add(err, c);
        return row;
    }

    private void showErrors(Map<String, String> errors) {
        errorLabels.forEach((key, label) -> label.setText(errors.getOrDefault(key, " ")));
        pack();
    }

    private void onSave() {
        Optional<LocalDate> parsed = PatientValidator.parseDate(dob.getText());
        ValidationResult r = validator.validate(name.getText(), phone.getText(), address.getText(),
                parsed.orElse(null), emergency.getText());
        if (parsed.isEmpty()) r.add(PatientValidator.DOB, "Use the format yyyy-MM-dd, e.g. 2000-05-17.");
        if (!r.isValid()) { showErrors(r.getErrors()); return; }

        try {
            LocalDate birth = parsed.get();
            if (existing == null) {
                saved = service.registerPatient(user, name.getText(), phone.getText(), address.getText(),
                        birth, emergency.getText());
            } else {
                Patient updated = new Patient(existing.getPatientId(), name.getText().trim(), phone.getText().trim(),
                        address.getText().trim(), birth, emergency.getText().trim(), existing.isActive());
                service.updatePatient(user, updated);
                saved = updated;
            }
            dispose();
        } catch (InvalidInputException ex) {            // rule the form could not know (e.g. duplicate)
            showErrors(Map.of(ex.getFieldName(), ex.getMessage()));
        } catch (HospitalException ex) {                // unauthorized, storage failure, ...
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Could not save", JOptionPane.ERROR_MESSAGE);
        }
    }
}
