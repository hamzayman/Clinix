
package hospital.gui;

import hospital.exception.HospitalException;
import hospital.model.Patient;
import hospital.model.User;
import hospital.security.Permission;
import hospital.service.PatientService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class PatientPanel extends JPanel {

    private static final String[] COLUMNS = {
            "Patient ID",
            "Patient Name",
            "Phone",
            "Age",
            "Emergency Contact",
            "Status"
    };

    private final User user;
    private final PatientService service;

    private final boolean canRegister;
    private final boolean canEdit;

    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 3 ? Integer.class : String.class;
        }
    };

    private final JTable table = new JTable(model);

    private final JTextField search = new JTextField(20);

    private final JComboBox<String> statusFilter = new JComboBox<>(new String[] {
            "All Patients", "Active", "Inactive"
    });

    private final JLabel countLabel = new JLabel();
    private final JLabel message = new JLabel(" ");

    private final CardLayout cards = new CardLayout();
    private final JPanel center = new JPanel(cards);

    private final List<Patient> shown = new ArrayList<>();

    public PatientPanel(User user, PatientService service) {

        this.user = user;
        this.service = service;

        canRegister = user.hasPermission(Permission.REGISTER_PATIENT);
        canEdit = user.hasPermission(Permission.EDIT_PATIENT);

        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);

        setBorder(
                BorderFactory.createEmptyBorder(28, 30, 20, 30));

        add(buildTop(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        refresh();
    }

    // ---------------- TOP SECTION ----------------

    private JPanel buildTop() {

        JPanel top = new JPanel(new BorderLayout(0, 22));
        top.setOpaque(false);

        // Title section
        JLabel title = new JLabel("Patient Directory");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
                "Manage patient records and information");
        subtitle.setFont(Theme.BODY);
        subtitle.setForeground(Theme.MUTED);

        countLabel.setFont(Theme.BODY.deriveFont(Font.BOLD));
        countLabel.setForeground(Theme.ACCENT);

        JPanel titleText = new JPanel(
                new GridLayout(3, 1, 0, 5));

        titleText.setOpaque(false);
        titleText.add(title);
        titleText.add(subtitle);
        titleText.add(countLabel);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        heading.add(titleText, BorderLayout.WEST);

        if (canRegister) {

            JButton addButton = Theme.button("+  Add Patient", Theme.PRIMARY);

            addButton.addActionListener(e -> onAdd());

            heading.add(addButton, BorderLayout.EAST);
        }

        // Search and filter section
        JPanel toolbar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 12));

        toolbar.setBackground(Theme.CARD);

        toolbar.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(3, 8, 3, 8)));

        JLabel searchLabel = new JLabel("Search");
        searchLabel.setForeground(Theme.MUTED);
        searchLabel.setFont(Theme.BODY);

        search.setToolTipText("Search by name, ID or phone");
        search.getAccessibleContext()
                .setAccessibleName("Search patients");

        Theme.styleInput(search);

        search.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        refresh();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        refresh();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        refresh();
                    }
                });

        JLabel filterLabel = new JLabel("Status");
        filterLabel.setForeground(Theme.MUTED);
        filterLabel.setFont(Theme.BODY);

        Theme.styleInput(statusFilter);

        statusFilter.addActionListener(e -> refresh());

        toolbar.add(searchLabel);
        toolbar.add(search);
        toolbar.add(filterLabel);
        toolbar.add(statusFilter);

        if (canEdit) {

            JButton editButton = Theme.button("Edit Patient", Theme.CARD_LIGHT);

            JButton toggleButton = Theme.button("Change Status", Theme.CARD_LIGHT);

            editButton.setForeground(Theme.TEXT);
            toggleButton.setForeground(Theme.DANGER);

            editButton.addActionListener(e -> onEdit());
            toggleButton.addActionListener(e -> onToggleActive());

            toolbar.add(editButton);
            toolbar.add(toggleButton);
        }

        top.add(heading, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.CENTER);

        return top;
    }

    // ---------------- TABLE SECTION ----------------

    private JPanel buildCenter() {

        JPanel container = new JPanel(new BorderLayout());

        container.setBackground(Theme.CARD);

        container.setBorder(
                BorderFactory.createLineBorder(Theme.BORDER));

        table.setRowHeight(46);
        table.setFont(Theme.BODY);
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.CARD);

        table.setSelectionBackground(Theme.SIDEBAR_ACTIVE);
        table.setSelectionForeground(Color.WHITE);

        table.setGridColor(Theme.BORDER);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.setAutoCreateRowSorter(true);

        table.setFillsViewportHeight(true);

        table.getTableHeader().setBackground(Theme.CARD_LIGHT);
        table.getTableHeader().setForeground(Theme.MUTED);
        table.getTableHeader().setFont(
                Theme.BODY.deriveFont(Font.BOLD));

        table.getTableHeader().setPreferredSize(
                new Dimension(0, 45));

        table.getTableHeader().setReorderingAllowed(false);

        table.setIntercellSpacing(new Dimension(0, 1));

        table.getColumnModel()
                .getColumn(5)
                .setCellRenderer(new StatusRenderer());

        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(170);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);

        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2 && canEdit) {
                    onEdit();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Theme.CARD);

        center.setOpaque(false);

        JLabel empty = new JLabel("", SwingConstants.CENTER);
        empty.setForeground(Theme.MUTED);
        empty.setFont(Theme.HEADING);

        center.add(scrollPane, "table");
        center.add(empty, "empty");

        container.add(center, BorderLayout.CENTER);

        return container;
    }

    // ---------------- FOOTER ----------------

    private JPanel buildFooter() {

        JPanel footer = new JPanel(new BorderLayout());

        footer.setOpaque(false);

        message.setFont(Theme.BODY);
        message.setForeground(Theme.SUCCESS);

        footer.add(message, BorderLayout.WEST);

        return footer;
    }

    // ---------------- DATA ----------------

    private void refresh() {

        try {

            String filter = (String) statusFilter.getSelectedItem();

            List<Patient> found = service.searchPatients(user, search.getText())
                    .stream()
                    .filter(p -> "All Patients".equals(filter)
                            || ("Active".equals(filter) == p.isActive()))
                    .toList();

            shown.clear();
            shown.addAll(found);

            model.setRowCount(0);

            for (Patient p : found) {

                model.addRow(new Object[] {
                        p.getPatientId(),
                        p.getName(),
                        p.getPhone(),
                        p.getAge(),
                        p.getEmergencyContact(),
                        p.isActive() ? "Active" : "Inactive"
                });
            }

            countLabel.setText(
                    found.size() + " patient(s) found");

            showEmptyOrTable();

        } catch (HospitalException e) {

            notifyUser(e.getMessage(), false);
        }
    }

    private void showEmptyOrTable() {

        if (!shown.isEmpty()) {
            cards.show(center, "table");
            return;
        }

        JLabel empty = (JLabel) center.getComponent(1);

        boolean filtering = !search.getText().isBlank()
                || !"All Patients".equals(
                        statusFilter.getSelectedItem());

        empty.setText(
                filtering
                        ? "No patients match your search."
                        : "No patients have been registered yet.");

        cards.show(center, "empty");
    }

    private Patient selectedPatient() {

        int viewRow = table.getSelectedRow();

        if (viewRow < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a patient first.",
                    "No Patient Selected",
                    JOptionPane.INFORMATION_MESSAGE);

            return null;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);

        return shown.get(modelRow);
    }

    // ---------------- ACTIONS ----------------

    private void onAdd() {

        PatientDialog dialog = new PatientDialog(
                SwingUtilities.getWindowAncestor(this),
                user,
                service,
                null);

        dialog.setVisible(true);

        if (dialog.getSavedPatient() != null) {

            notifyUser(
                    "Patient " +
                            dialog.getSavedPatient().getPatientId()
                            + " registered successfully.",
                    true);

            refresh();
        }
    }

    private void onEdit() {

        Patient p = selectedPatient();

        if (p == null)
            return;

        PatientDialog dialog = new PatientDialog(
                SwingUtilities.getWindowAncestor(this),
                user,
                service,
                p);

        dialog.setVisible(true);

        if (dialog.getSavedPatient() != null) {

            notifyUser(
                    "Patient " + p.getPatientId()
                            + " updated successfully.",
                    true);

            refresh();
        }
    }

    private void onToggleActive() {

        Patient p = selectedPatient();

        if (p == null)
            return;

        String action = p.isActive()
                ? "deactivate"
                : "activate";

        int result = JOptionPane.showConfirmDialog(
                this,
                "Do you want to " + action + " " + p.getName() + "?",
                "Confirm Status Change",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result != JOptionPane.YES_OPTION)
            return;

        try {

            service.setPatientActive(
                    user,
                    p.getPatientId(),
                    !p.isActive());

            notifyUser(
                    "Patient status updated successfully.",
                    true);

        } catch (HospitalException e) {

            notifyUser(e.getMessage(), false);

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        refresh();
    }

    private void notifyUser(String text, boolean success) {

        message.setForeground(
                success ? Theme.SUCCESS : Theme.DANGER);

        message.setText(text);
    }

    // ---------------- STATUS RENDERER ----------------

    private static class StatusRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focus,
                int row,
                int column) {

            super.getTableCellRendererComponent(
                    table, value, selected, focus, row, column);

            setFont(Theme.BODY.deriveFont(Font.BOLD));
            setHorizontalAlignment(SwingConstants.CENTER);

            if (!selected) {

                setBackground(Theme.CARD);

                if ("Active".equals(value)) {
                    setForeground(Theme.SUCCESS);
                } else {
                    setForeground(Theme.DANGER);
                }

            } else {

                setForeground(Color.WHITE);
                setBackground(Theme.SIDEBAR_ACTIVE);
            }

            return this;
        }
    }
}
