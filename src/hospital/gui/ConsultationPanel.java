package hospital.gui;

import hospital.AppContext;
import hospital.exception.HospitalException;
import hospital.model.*;
import hospital.model.Appointment.Appointment;
import hospital.model.Consultation.*;
import hospital.observer.EventType;
import hospital.observer.HospitalEvent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Medical consultation workspace
public class ConsultationPanel extends JPanel {
    private final User user;
    private final AppContext ctx;

    private final JPanel bannerSlot = new JPanel(new BorderLayout());
    private final JTextField appointmentIdField = new JTextField(12);
    private final JTextField consultationIdField = new JTextField(12);

    private final JTextField bpField   = new JTextField("120/80", 10);
    private final JTextField hrField   = new JTextField("75", 6);
    private final JTextField tempField = new JTextField("36.8", 6);
    private final JTextField o2Field   = new JTextField("98", 6);

    private final JTextField symptomsField  = new JTextField();
    private final JTextField diagnosisField = new JTextField();
    private final JTextArea notesArea       = new JTextArea(4, 30);

    // Test request
    private final JTextField testField = new JTextField("CBC", 12);
    private final DefaultListModel<String> testsModel = new DefaultListModel<>();
    private final JList<String> testsList = new JList<>(testsModel);

    // Prescription items
    private final DefaultTableModel rxModel = new DefaultTableModel(
            new String[]{"Med ID", "Name", "Dosage", "Frequency", "Days", "Qty"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable rxTable = new JTable(rxModel);
    private final List<PrescriptionItem> rxItems = new ArrayList<>();

    // Patient history sidebar
    private final DefaultTableModel historyModel = new DefaultTableModel(
            new String[]{"Consultation", "Date", "Diagnosis"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable historyTable = new JTable(historyModel);

    private String currentPatientId = null;

    public ConsultationPanel(User user, AppContext ctx) {
        this.user = user;
        this.ctx = ctx;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.WORKSPACE_WHITE);
        setBorder(Theme.padding(22, 28, 22, 28));

        // Top action bar
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        Theme.styleInput(appointmentIdField);
        Theme.styleInput(consultationIdField);
        consultationIdField.setEditable(false);
        JButton startBtn = Theme.toolbarButton("Start Consultation");
        startBtn.addActionListener(e -> onStart());
        left.add(Theme.microLabel("APPOINTMENT ID"));
        left.add(appointmentIdField);
        left.add(startBtn);
        left.add(Theme.microLabel("CONSULTATION ID"));
        left.add(consultationIdField);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        right.setOpaque(false);
        JButton saveBtn     = Theme.toolbarButton("Save Vitals & Notes");
        JButton completeBtn = Theme.ctaButton("Complete Visit");
        saveBtn.addActionListener(e -> onSave());
        completeBtn.addActionListener(e -> onComplete());
        right.add(saveBtn);
        right.add(completeBtn);

        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        bannerSlot.setOpaque(false);
        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(bannerSlot, BorderLayout.SOUTH);

        // Form body
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        JPanel vitalsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        vitalsRow.setOpaque(false);
        vitalsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JTextField tf : new JTextField[]{bpField, hrField, tempField, o2Field}) Theme.styleInput(tf);
        vitalsRow.add(Theme.microLabel("BP"));   vitalsRow.add(bpField);
        vitalsRow.add(Theme.microLabel("HR"));   vitalsRow.add(hrField);
        vitalsRow.add(Theme.microLabel("TEMP")); vitalsRow.add(tempField);
        vitalsRow.add(Theme.microLabel("O2 %")); vitalsRow.add(o2Field);

        Theme.styleInput(symptomsField);
        Theme.styleInput(diagnosisField);
        Theme.styleInput(notesArea);

        // Tests row
        JPanel testsRow = new JPanel(new BorderLayout(8, 4));
        testsRow.setOpaque(false);
        JPanel testInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        testInput.setOpaque(false);
        Theme.styleInput(testField);
        JButton addTestBtn = Theme.toolbarButton("Request Test");
        addTestBtn.addActionListener(e -> onRequestTest());
        testInput.add(Theme.microLabel("TEST"));
        testInput.add(testField);
        testInput.add(addTestBtn);
        testsRow.add(testInput, BorderLayout.NORTH);
        testsRow.add(new JScrollPane(testsList), BorderLayout.CENTER);

        // Prescription row
        JPanel rxSection = new JPanel(new BorderLayout(0, 6));
        rxSection.setOpaque(false);
        JPanel rxActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rxActions.setOpaque(false);
        JButton addRxBtn  = Theme.toolbarButton("+ Add Medication");
        JButton saveRxBtn = Theme.ctaButton("Save Prescription");
        addRxBtn.addActionListener(e -> onAddRx());
        saveRxBtn.addActionListener(e -> onSavePrescription());
        rxActions.add(addRxBtn);
        rxActions.add(saveRxBtn);
        Theme.styleTable(rxTable);
        rxSection.add(rxActions, BorderLayout.NORTH);
        rxSection.add(new JScrollPane(rxTable), BorderLayout.CENTER);

        body.add(section("Vital Signs", vitalsRow));
        body.add(section("Symptoms", symptomsField));
        body.add(section("Diagnosis", diagnosisField));
        body.add(section("Clinical Notes", new JScrollPane(notesArea)));
        body.add(section("Requested Tests", testsRow));
        body.add(section("Prescription", rxSection));

        // History sidebar
        Theme.styleTable(historyTable);
        JScrollPane historyScroll = new JScrollPane(historyTable);
        historyScroll.setBorder(BorderFactory.createTitledBorder("Patient History"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(body), historyScroll);
        split.setResizeWeight(0.72);

        add(north, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    private JPanel section(String heading, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.HAIRLINE),
                Theme.padding(10, 0, 12, 0)));
        JLabel h = new JLabel(heading);
        h.setFont(Theme.SECTION_HEADING);
        h.setForeground(Theme.INK_CHARCOAL);
        p.add(h, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void onStart() {
        try {
            String aptId = appointmentIdField.getText().trim();
            Appointment apt = ctx.appointmentRepo().findById(aptId);
            if (apt != null) {
                currentPatientId = apt.getPatientId();
                loadHistory();
            }
            Consultation c = ctx.consultationService().startConsultation(user, aptId);
            consultationIdField.setText(c.getConsultationId());
            showBanner(true, "Consultation " + c.getConsultationId() + " started.");
        } catch (HospitalException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void loadHistory() {
        historyModel.setRowCount(0);
        if (currentPatientId == null) return;
        try {
            List<Consultation> hist = ctx.consultationService().getPatientHistory(user, currentPatientId);
            for (Consultation c : hist) {
                historyModel.addRow(new Object[]{
                        c.getConsultationId(), c.getDate(), c.getDiagnosis()
                });
            }
        } catch (HospitalException ignored) { }
    }

    private void onSave() {
        String cid = consultationIdField.getText().trim();
        if (cid.isEmpty()) { showBanner(false, "Start a consultation first."); return; }
        try {
            ctx.consultationService().updateVitals(user, cid,
                    bpField.getText().trim(),
                    Integer.parseInt(hrField.getText().trim()),
                    Double.parseDouble(tempField.getText().trim()),
                    Integer.parseInt(o2Field.getText().trim()));
            ctx.consultationService().recordDiagnosis(user, cid,
                    diagnosisField.getText().trim(), notesArea.getText().trim());
            // Save symptoms directly via consultationRepo if no service method exists
            Consultation c = ctx.consultationRepo().findById(cid);
            if (c != null) {
                c.setSymptoms(symptomsField.getText().trim());
                ctx.consultationRepo().save(c);
            }
            showBanner(true, "Vitals, symptoms and diagnosis saved.");
        } catch (HospitalException | RuntimeException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onRequestTest() {
        String cid = consultationIdField.getText().trim();
        if (cid.isEmpty()) { showBanner(false, "Start a consultation first."); return; }
        String test = testField.getText().trim();
        if (test.isEmpty()) return;
        try {
            ctx.consultationService().requestTest(user, cid, test);
            testsModel.addElement(test);
            testField.setText("");
            showBanner(true, "Test requested: " + test);
        } catch (HospitalException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onAddRx() {
        JTextField medId = new JTextField("M-1001");
        JTextField name  = new JTextField("Paracetamol");
        JTextField dose  = new JTextField("500mg");
        JTextField freq  = new JTextField("3x/day");
        JTextField days  = new JTextField("5");
        JTextField qty   = new JTextField("15");
        JTextField instr = new JTextField("After food");
        JPanel p = new JPanel(new GridLayout(7, 2, 6, 6));
        p.add(new JLabel("Medication ID")); p.add(medId);
        p.add(new JLabel("Name")); p.add(name);
        p.add(new JLabel("Dosage")); p.add(dose);
        p.add(new JLabel("Frequency")); p.add(freq);
        p.add(new JLabel("Duration (days)")); p.add(days);
        p.add(new JLabel("Quantity")); p.add(qty);
        p.add(new JLabel("Instructions")); p.add(instr);
        if (JOptionPane.showConfirmDialog(this, p, "Add Medication",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            PrescriptionItem item = new PrescriptionItem(
                    medId.getText().trim(), name.getText().trim(), dose.getText().trim(),
                    freq.getText().trim(), Integer.parseInt(days.getText().trim()),
                    instr.getText().trim(), Integer.parseInt(qty.getText().trim()), 0);
            rxItems.add(item);
            rxModel.addRow(new Object[]{
                    item.getMedicationId(), item.getMedicationName(), item.getDosage(),
                    item.getFrequency(), item.getDurationDays(), item.getQuantity()
            });
        } catch (RuntimeException ex) {
            showBanner(false, "Check medication values: " + ex.getMessage());
        }
    }

    private void onSavePrescription() {
        String cid = consultationIdField.getText().trim();
        if (cid.isEmpty()) { showBanner(false, "Start a consultation first."); return; }
        if (rxItems.isEmpty()) { showBanner(false, "Add at least one medication first."); return; }
        try {
            Prescription rx = ctx.consultationService().prescribe(user, cid, rxItems);
            showBanner(true, "Prescription " + rx.getPrescriptionId() + " created.");
            rxItems.clear();
            rxModel.setRowCount(0);
        } catch (HospitalException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onComplete() {
        String cid = consultationIdField.getText().trim();
        if (cid.isEmpty()) { showBanner(false, "Start a consultation first."); return; }
        try {
            ctx.consultationService().completeConsultation(user, cid);
            ctx.eventPublisher().publish(new HospitalEvent(
                    EventType.APPOINTMENT_CHANGED,
                    "Consultation completed: " + cid,
                    LocalDateTime.now()));
            showBanner(true, "Consultation " + cid + " completed.");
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