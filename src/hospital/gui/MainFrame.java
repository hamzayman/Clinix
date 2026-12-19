package hospital.gui;

import hospital.AppContext;
import hospital.model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

// two-column Acuity-style shell: #F8F8F8 left rail + #FFFFFF workspace
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel pageTitle = new JLabel();
    private final Map<Module, JButton> navButtons = new EnumMap<>(Module.class);

    private final User user;
    private final AppContext ctx;

    public MainFrame(User user, AppContext ctx) {
        super("CareFlow | Hospital Management System");
        this.user = user;
        this.ctx = ctx;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1024, 650));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.WORKSPACE_WHITE);

        add(buildSidebar(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.WORKSPACE_WHITE);
        right.add(buildHeader(), BorderLayout.NORTH);

        content.setBackground(Theme.WORKSPACE_WHITE);
        right.add(content, BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);

        show(Module.OVERVIEW);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR_MIST);
        sidebar.setPreferredSize(new Dimension(256, 0));
        sidebar.setBorder(new EmptyBorder(24, 24, 20, 24));

        // Top brand + nav links
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JLabel brand = new JLabel("CareFlow");
        brand.setFont(Theme.MODULE_TITLE);
        brand.setForeground(Theme.INK_CHARCOAL);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = Theme.microLabel("HOSPITAL MANAGEMENT");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(brand);
        top.add(Box.createVerticalStrut(4));
        top.add(sub);
        top.add(Box.createVerticalStrut(24));

        for (Module module : Module.values()) {
            if (!module.isVisibleTo(user)) continue;

            JPanel page = buildPage(module);
            content.add(page, module.name());

            JButton nav = new JButton(module.getLabel());
            nav.setHorizontalAlignment(SwingConstants.LEFT);
            nav.setAlignmentX(Component.LEFT_ALIGNMENT);
            nav.setContentAreaFilled(false);
            nav.setBorderPainted(true);
            nav.setFocusPainted(false);
            nav.setOpaque(false);
            nav.setFont(Theme.BODY.deriveFont(Font.BOLD));
            nav.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            nav.addActionListener(e -> show(module));

            navButtons.put(module, nav);
            top.add(nav);
            top.add(Box.createVerticalStrut(8));
        }

        // Bottom user info + logout
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.HAIRLINE));

        JLabel name = new JLabel(user.getFullName());
        name.setFont(Theme.BODY.deriveFont(Font.BOLD));
        name.setForeground(Theme.INK_CHARCOAL);

        JLabel role = Theme.microLabel(user.getRole().getName());

        JButton logoutBtn = Theme.deleteLink("Log out");
        logoutBtn.setBorder(Theme.padding(6, 0, 0, 0));
        logoutBtn.addActionListener(e -> logout());

        bottom.add(Box.createVerticalStrut(12));
        bottom.add(name);
        bottom.add(Box.createVerticalStrut(2));
        bottom.add(role);
        bottom.add(Box.createVerticalStrut(6));
        bottom.add(logoutBtn);

        sidebar.add(top, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.WORKSPACE_WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.HAIRLINE),
                new EmptyBorder(18, 28, 16, 28)));

        pageTitle.setFont(Theme.RECORD_TITLE);
        pageTitle.setForeground(Theme.INK_CHARCOAL);

        JLabel status = Theme.microLabel(user.getRole().getName() + "  •  ONLINE");
        header.add(pageTitle, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);
        return header;
    }

    private JPanel buildPage(Module module) {
        return switch (module) {
            case OVERVIEW      -> new DashboardPanel(user, ctx);
            case PATIENTS      -> new PatientPanel(user, ctx.patientService());
            case DOCTORS       -> buildDoctorsTabs();
            case APPOINTMENTS  -> new AppointmentPanel(user, ctx);
            case QUEUE         -> new QueuePanel(user, ctx);
            case CONSULTATIONS -> new ConsultationPanel(user, ctx);
            case PHARMACY      -> new PharmacyPanel(user, ctx);
            case BILLING       -> new BillingPanel(user, ctx);
            case REPORTS       -> new ReportsPanel(user, ctx);
            case USERS         -> new UsersPanel(user, ctx);
        };
    }

    private JPanel buildDoctorsTabs() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.WORKSPACE_WHITE);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.WORKSPACE_WHITE);
        tabs.addTab("Doctors", new DoctorPanel(user, ctx.doctorService()));
        tabs.addTab("Departments", new DepartmentPanel(user, ctx.departmentService(), ctx.doctorService()));
        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private void show(Module module) {
        if (!navButtons.containsKey(module)) return;
        cards.show(content, module.name());
        pageTitle.setText(module.getLabel());

        navButtons.forEach((m, btn) -> {
            boolean active = (m == module);
            btn.setForeground(active ? Theme.INK_CHARCOAL : Theme.MUTED_LABEL);
            btn.setBorder(active
                    ? BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.INK_CHARCOAL),
                            new EmptyBorder(4, 0, 4, 0))
                    : new EmptyBorder(4, 0, 6, 0));
        });
    }

    private void logout() {
        int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (result == JOptionPane.YES_OPTION) {
            new LoginFrame(ctx).setVisible(true);
            dispose();
        }
    }
}
