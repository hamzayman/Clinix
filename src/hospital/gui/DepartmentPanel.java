package hospital.gui;

import hospital.exception.HospitalException;
import hospital.model.*;
import hospital.security.Permission;
import hospital.service.DepartmentService;
import hospital.service.DoctorService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DepartmentPanel extends JPanel {
    private final User user;
    private final DepartmentService service;
    private final DoctorService doctorService;

    private final DefaultListModel<Department> model = new DefaultListModel<>();
    private final JList<Department> list = new JList<>(model);
    private final JTextArea details = new JTextArea();

    public DepartmentPanel(User user, DepartmentService service,
                           DoctorService doctorService) {
        this.user = user;
        this.service = service;
        this.doctorService = doctorService;

        setLayout(new BorderLayout(12, 12));
        setBorder(Theme.padding(20, 24, 20, 24));
        setBackground(Theme.BACKGROUND);

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer((l, d, index, selected, focus) -> {
            JLabel label = new JLabel(d.getName());
            label.setOpaque(true);
            label.setBorder(Theme.padding(10, 10, 10, 10));
            label.setBackground(selected ? Theme.SIDEBAR_ACTIVE : Theme.CARD);
            label.setForeground(Theme.TEXT);
            return label;
        });

        details.setEditable(false);
        details.setFont(Theme.BODY);
        details.setLineWrap(true);
        list.addListSelectionListener(e -> showDetails());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(list), new JScrollPane(details));
        split.setResizeWeight(0.35);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);

        if (user.hasPermission(Permission.MANAGE_DEPARTMENTS)) {
            button(actions, "Add Department", () -> rename(null));
            button(actions, "Rename", () -> rename(list.getSelectedValue()));
            button(actions, "Assign Doctor", this::assign);
            button(actions, "Remove Doctor", this::remove);
        }

        add(actions, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        refresh();
    }

    private void button(JPanel panel, String label, Runnable action) {
        JButton b = Theme.button(label, Theme.PRIMARY);
        b.addActionListener(e -> action.run());
        panel.add(b);
    }

    private void refresh() {
        try {
            model.clear();
            for (Department d : service.searchDepartments(user, "")) {
                model.addElement(d);
            }
            if (!model.isEmpty()) list.setSelectedIndex(0);
            showDetails();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void showDetails() {
        Department d = list.getSelectedValue();
        if (d == null) {
            details.setText("");
            return;
        }

        StringBuilder text = new StringBuilder(d.getName() + "\n\nDoctors:\n");
        for (Doctor doctor : d.getDoctors()) {
            text.append("• ").append(doctor.getName())
                    .append(" — ").append(doctor.getSpecialty()).append("\n");
        }
        details.setText(text.toString());
    }

    private void rename(Department d) {
        String name = JOptionPane.showInputDialog(this, "Department name:",
                d == null ? "" : d.getName());
        if (name == null) return;

        try {
            if (d == null) service.addDepartment(user, name);                 // CHANGED (was createDepartment)
            else service.updateDepartment(user, d.getDepartmentId(), name);
            refresh();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void assign() {
        Department d = list.getSelectedValue();
        if (d == null) return;

        try {
            List<Doctor> doctors = doctorService.searchDoctors(user, "");
            if (doctors.isEmpty()) return;

            String[] names = doctors.stream()
                    .map(x -> x.getDoctorId() + " - " + x.getName())
                    .toArray(String[]::new);

            String choice = (String) JOptionPane.showInputDialog(this,
                    "Select a doctor", "Assign Doctor",
                    JOptionPane.PLAIN_MESSAGE, null, names, names[0]);

            if (choice == null) return;
            int index = java.util.Arrays.asList(names).indexOf(choice);
            service.assignDepartment(user,                                    // CHANGED (was assignDoctor)
                    doctors.get(index).getDoctorId(),                         // doctorId now first
                    d.getDepartmentId());                                     // departmentId now second
            refresh();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void remove() {
        Department d = list.getSelectedValue();
        if (d == null || d.getDoctors().isEmpty()) return;

        String[] names = d.getDoctors().stream()
                .map(x -> x.getDoctorId() + " - " + x.getName())
                .toArray(String[]::new);

        String choice = (String) JOptionPane.showInputDialog(this,
                "Select a doctor to remove", "Remove Doctor",
                JOptionPane.PLAIN_MESSAGE, null, names, names[0]);

        if (choice == null) return;
        int index = java.util.Arrays.asList(names).indexOf(choice);

        try {
            service.removeDoctor(user, d.getDepartmentId(),
                    d.getDoctors().get(index).getDoctorId());
            refresh();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void error(HospitalException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(),
                "Department Error", JOptionPane.ERROR_MESSAGE);
    }
}