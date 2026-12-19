package hospital.gui;

import hospital.AppContext;
import hospital.exception.HospitalException;
import hospital.model.Appointment.Appointment;
import hospital.model.DashboardSummary;
import hospital.model.User;
import hospital.observer.EventType;
import hospital.observer.HospitalEvent;
import hospital.observer.HospitalListener;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

// Overview dashboard in Acuity light-mode style
public class DashboardPanel extends JPanel implements HospitalListener {
    private final User user;
    private final AppContext ctx;

    private final JLabel patientsVal = statValue("0");
    private final JLabel apptsVal    = statValue("0");
    private final JLabel queueVal    = statValue("0");
    private final JLabel revenueVal  = statValue("EGP 0");

    private final JPanel alertSlot = new JPanel(new BorderLayout());
    private final DefaultTableModel scheduleModel = new DefaultTableModel(
            new String[]{"ID", "Time", "Patient", "Doctor", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public DashboardPanel(User user, AppContext ctx) {
        this.user = user;
        this.ctx = ctx;

        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.WORKSPACE_WHITE);
        setBorder(Theme.padding(22, 28, 22, 28));

        // Top action bar
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel welcome = new JLabel("Welcome, " + user.getFullName());
        welcome.setFont(Theme.RECORD_TITLE);
        welcome.setForeground(Theme.INK_CHARCOAL);
        JButton refresh = Theme.toolbarButton("Refresh");
        refresh.addActionListener(e -> load());
        top.add(welcome, BorderLayout.WEST);
        top.add(refresh, BorderLayout.EAST);

        // Stat cards row
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("PATIENTS", patientsVal));
        stats.add(statCard("TODAY'S APPOINTMENTS", apptsVal));
        stats.add(statCard("WAITING QUEUE", queueVal));
        stats.add(statCard("REVENUE TODAY", revenueVal));

        alertSlot.setOpaque(false);

        JPanel north = new JPanel();
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.setOpaque(false);
        north.add(top);
        north.add(Box.createVerticalStrut(16));
        north.add(stats);
        north.add(Box.createVerticalStrut(14));
        north.add(alertSlot);

        // Today's schedule table
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        JLabel heading = new JLabel("Today's Schedule");
        heading.setFont(Theme.SECTION_HEADING);
        heading.setForeground(Theme.INK_CHARCOAL);

        JTable table = new JTable(scheduleModel);
        Theme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.HAIRLINE));
        scroll.getViewport().setBackground(Theme.WORKSPACE_WHITE);

        center.add(heading, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        add(north, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        // Subscribe to observer events
        if (ctx.eventPublisher() != null) {
            ctx.eventPublisher().subscribe(this);
        }

        load();
    }

    @Override
    public void onEvent(HospitalEvent event) {
        // Refresh on any relevant change (skip harmless types if desired)
        if (event == null) return;
        EventType t = event.type();
        if (t == EventType.PATIENT_CHANGED
                || t == EventType.APPOINTMENT_CHANGED
                || t == EventType.QUEUE_CHANGED
                || t == EventType.STOCK_CHANGED
                || t == EventType.PAYMENT_RECORDED) {
            SwingUtilities.invokeLater(this::load);
        }
    }

    private void load() {
        try {
            DashboardSummary s = ctx.reportService().getDashboardSummary(user);
            patientsVal.setText(String.valueOf(s.totalPatients()));
            apptsVal.setText(String.valueOf(s.todayAppointments()));
            queueVal.setText(String.valueOf(s.waitingQueue()));
            revenueVal.setText(String.format("EGP %.2f", s.todayRevenue()));

            alertSlot.removeAll();
            if (s.lowStockMedications() > 0) {
                alertSlot.add(Theme.creamBanner(
                        s.lowStockMedications() + " medication(s) are low or out of stock in Pharmacy.",
                        null, null), BorderLayout.CENTER);
            }
            alertSlot.revalidate();
            alertSlot.repaint();
        } catch (HospitalException ignored) { }

        scheduleModel.setRowCount(0);
        LocalDate today = LocalDate.now();
        List<Appointment> list = ctx.appointmentRepo().findAll().stream()
                .filter(a -> a.getDate().equals(today))
                .toList();
        for (Appointment a : list) {
            scheduleModel.addRow(new Object[]{
                    a.getAppointmentID(),
                    a.getStartTime() + " - " + a.getEndTime(),
                    a.getPatientId(),
                    a.getDoctorId(),
                    a.getStatus().name()
            });
        }
    }

    private JPanel statCard(String label, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Theme.SIDEBAR_MIST);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.HAIRLINE),
                Theme.padding(14, 16, 14, 16)));
        card.add(Theme.microLabel(label), BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private static JLabel statValue(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.MODULE_TITLE);
        l.setForeground(Theme.INK_CHARCOAL);
        return l;
    }
}