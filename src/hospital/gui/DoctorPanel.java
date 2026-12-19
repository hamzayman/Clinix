package hospital.gui;

import hospital.exception.HospitalException;
import hospital.model.Doctor;
import hospital.model.User;
import hospital.security.Permission;
import hospital.service.DoctorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DoctorPanel extends JPanel {
    private final User user;
    private final DoctorService service;

    private final JTextField search = new JTextField(18);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Specialty", "Fee", "Minutes", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private List<Doctor> shown = List.of();

    public DoctorPanel(User user, DoctorService service) {
        this.user = user;
        this.service = service;

        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.padding(20, 24, 20, 24));

        JLabel title = new JLabel("Doctor Directory");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(new JLabel("Search:"));
        top.add(search);

        JButton find = Theme.button("Search", Theme.PRIMARY);
        find.addActionListener(e -> refresh());
        search.addActionListener(e -> refresh());
        top.add(find);

        if (user.hasPermission(Permission.MANAGE_DOCTORS)) {
            JButton add = Theme.button("Add Doctor", Theme.PRIMARY);
            JButton edit = Theme.button("Edit", Theme.CARD_LIGHT);
            JButton status = Theme.button("Change Status", Theme.CARD_LIGHT);

            add.addActionListener(e -> openDialog(null));
            edit.addActionListener(e -> {
                Doctor doctor = selected();
                if (doctor != null) openDialog(doctor);
            });
            status.addActionListener(e -> toggleStatus());

            top.add(add);
            top.add(edit);
            top.add(status);
        }

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(top, BorderLayout.CENTER);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(30);

        add(header, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private Doctor selected() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return shown.get(table.convertRowIndexToModel(row));
    }

    private void refresh() {
        try {
            shown = service.searchDoctors(user, search.getText());
            model.setRowCount(0);

            for (Doctor d : shown) {
                model.addRow(new Object[]{
                        d.getDoctorId(), d.getName(), d.getSpecialty(),
                        d.getConsultationFee(), d.getAppointmentDuration(),
                        d.isActive() ? "Active" : "Inactive"
                });
            }
        } catch (HospitalException e) {
            error(e.getMessage());
        }
    }

    private void openDialog(Doctor existing) {
        new DoctorDialog(
                SwingUtilities.getWindowAncestor(this),
                user, service, existing).setVisible(true);
        refresh();
    }

    private void toggleStatus() {
        Doctor d = selected();
        if (d == null) return;

        int answer = JOptionPane.showConfirmDialog(this,
                "Change status for " + d.getName() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) return;

        try {
            service.setDoctorActive(user, d.getDoctorId(), !d.isActive());
            refresh();
        } catch (HospitalException e) {
            error(e.getMessage());
        }
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Doctor Error", JOptionPane.ERROR_MESSAGE);
    }
}