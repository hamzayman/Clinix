package hospital.gui;

import hospital.AppContext;
import hospital.exception.HospitalException;
import hospital.model.Consultation.Consultation;
import hospital.model.User;
import javax.swing.*;
import java.awt.*;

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

        // Form body with hairline dividers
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

        body.add(section("Vital Signs", vitalsRow));
        body.add(section("Symptoms", symptomsField));
        body.add(section("Diagnosis", diagnosisField));
        body.add(section("Clinical Notes", new JScrollPane(notesArea)));

        add(north, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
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
            Consultation c = ctx.consultationService().startConsultation(user, appointmentIdField.getText().trim());
            consultationIdField.setText(c.getConsultationId());
            showBanner(true, "Consultation " + c.getConsultationId() + " started.");
        } catch (HospitalException ex) {
            showBanner(false, ex.getMessage());
        }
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
            showBanner(true, "Vitals and diagnosis saved.");
        } catch (HospitalException | RuntimeException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onComplete() {
        String cid = consultationIdField.getText().trim();
        if (cid.isEmpty()) { showBanner(false, "Start a consultation first."); return; }
        try {
            ctx.consultationService().completeConsultation(user, cid);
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
