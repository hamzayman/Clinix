package hospital.gui;

import hospital.AppContext;
import hospital.exception.HospitalException;
import hospital.model.Queue.QueueEntry;
import hospital.model.User;
import hospital.observer.EventType;
import hospital.observer.HospitalEvent;
import hospital.observer.HospitalListener;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Live patient queue screen
public class QueuePanel extends JPanel implements HospitalListener {
    private final User user;
    private final AppContext ctx;

    private final JTextField doctorFilter = new JTextField("D-1001", 10);
    private final JLabel avgWaitLabel = new JLabel("Avg wait: 0 min");
    private final JPanel bannerSlot = new JPanel(new BorderLayout());
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Token", "Appointment", "Patient", "Doctor", "Priority", "Wait (min)", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public QueuePanel(User user, AppContext ctx) {
        this.user = user;
        this.ctx = ctx;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.WORKSPACE_WHITE);
        setBorder(Theme.padding(22, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        Theme.styleInput(doctorFilter);
        JButton refreshBtn = Theme.toolbarButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        avgWaitLabel.setFont(Theme.BODY);
        avgWaitLabel.setForeground(Theme.MUTED_LABEL);
        left.add(Theme.microLabel("DOCTOR ID"));
        left.add(doctorFilter);
        left.add(refreshBtn);
        left.add(avgWaitLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        right.setOpaque(false);
        JButton callNextBtn = Theme.ctaButton("Call Next");
        JButton noRespBtn   = Theme.toolbarButton("No Response");
        callNextBtn.addActionListener(e -> onCallNext());
        noRespBtn.addActionListener(e -> onNoResponse());
        right.add(callNextBtn);
        right.add(noRespBtn);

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

        if (ctx.eventPublisher() != null) {
            ctx.eventPublisher().subscribe(this);
        }

        refresh();
    }

    @Override
    public void onEvent(HospitalEvent event) {
        if (event == null) return;
        if (event.type() == EventType.QUEUE_CHANGED
                || event.type() == EventType.APPOINTMENT_CHANGED) {
            SwingUtilities.invokeLater(this::refresh);
        }
    }

    private void refresh() {
        model.setRowCount(0);
        for (QueueEntry q : ctx.queueRepo().findAll()) {
            String aptId = q.getAppointment() == null ? "" : q.getAppointment().getAppointmentID();
            String patId = q.getAppointment() == null ? "" : q.getAppointment().getPatientId();
            String docId = q.getAppointment() == null ? "" : q.getAppointment().getDoctorId();
            model.addRow(new Object[]{
                    q.getToken(), aptId, patId, docId,
                    q.getPriority().name(), q.getWaitMinutes(), q.getStatus().name()
            });
        }
        avgWaitLabel.setText("Avg wait: " + ctx.queueService().getAverageWaitMinutes() + " min");
    }

    private void onCallNext() {
        try {
            QueueEntry next = ctx.queueService().callNext(user, doctorFilter.getText().trim());
            showBanner(true, "Called token " + next.getToken() + ".");
            ctx.eventPublisher().publish(new HospitalEvent(
                    EventType.QUEUE_CHANGED,
                    "Called token " + next.getToken(),
                    java.time.LocalDateTime.now()));
            refresh();
        } catch (HospitalException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onNoResponse() {
        int row = table.getSelectedRow();
        if (row < 0) { showBanner(false, "Select a queue entry first."); return; }
        String token = String.valueOf(model.getValueAt(row, 0));
        try {
            ctx.queueService().markNoResponse(user, token);
            showBanner(true, "Marked " + token + " as NO_RESPONSE.");
            ctx.eventPublisher().publish(new HospitalEvent(
                    EventType.QUEUE_CHANGED,
                    "Marked " + token + " as NO_RESPONSE",
                    java.time.LocalDateTime.now()));
            refresh();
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