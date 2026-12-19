
package hospital.gui;

import hospital.AppContext;
import hospital.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    private final JLabel pageTitle = new JLabel();

    private final Map<Module, JButton> navButtons =
            new EnumMap<>(Module.class);

    private final User user;
    private final AppContext ctx;

    public MainFrame(User user, AppContext ctx) {

        super("CareFlow | Hospital Management System");

        this.user = user;
        this.ctx = ctx;

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setSize(1250, 780);
        setMinimumSize(new Dimension(1000, 650));

        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        getContentPane().setBackground(Theme.BACKGROUND);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildHeader(), BorderLayout.NORTH);

        content.setBackground(Theme.BACKGROUND);

        add(content, BorderLayout.CENTER);

        // Build pages before showing the initial one.
        buildPages();

        show(Module.OVERVIEW);
    }

    // =================================================
    // SIDEBAR
    // =================================================

    private JPanel buildSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        sidebar.setBackground(Theme.SIDEBAR);

        sidebar.setPreferredSize(new Dimension(245, 0));

        sidebar.setBorder(
                new EmptyBorder(25, 16, 20, 16)
        );

        // Brand
        JPanel brandPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        brandPanel.setOpaque(false);
        brandPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logo = new JLabel("✚");

        logo.setFont(new Font("SansSerif", Font.BOLD, 27));
        logo.setForeground(Theme.ACCENT);

        JLabel brand = new JLabel("CareFlow");

        brand.setFont(new Font("SansSerif", Font.BOLD, 23));
        brand.setForeground(Theme.TEXT);

        brandPanel.add(logo);
        brandPanel.add(brand);

        sidebar.add(brandPanel);

        JLabel brandSubtitle = new JLabel("HOSPITAL MANAGEMENT");

        brandSubtitle.setFont(Theme.SMALL);
        brandSubtitle.setForeground(Theme.MUTED);

        brandSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandSubtitle.setBorder(
                new EmptyBorder(5, 5, 35, 0)
        );

        sidebar.add(brandSubtitle);

        // Navigation label
        JLabel navigationLabel = new JLabel("MAIN MENU");

        navigationLabel.setFont(
                Theme.SMALL.deriveFont(Font.BOLD)
        );

        navigationLabel.setForeground(Theme.MUTED);

        navigationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        navigationLabel.setBorder(
                new EmptyBorder(0, 8, 12, 0)
        );

        sidebar.add(navigationLabel);

        // Navigation buttons
        for (Module module : Module.values()) {

            if (!module.isVisibleTo(user)) {
                continue;
            }

            content.add(
                    buildPage(module),
                    module.name()
            );

            JButton button = createNavigationButton(module);

            navButtons.put(module, button);

            sidebar.add(button);

            sidebar.add(Box.createVerticalStrut(7));
        }

        sidebar.add(Box.createVerticalGlue());

        // User information
        JPanel userCard = new JPanel();

        userCard.setLayout(
                new BoxLayout(userCard, BoxLayout.Y_AXIS)
        );

        userCard.setBackground(Theme.CARD_LIGHT);

        userCard.setBorder(
                new EmptyBorder(13, 13, 13, 13)
        );

        userCard.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 75)
        );

        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userName = new JLabel(user.getFullName());

        userName.setForeground(Theme.TEXT);
        userName.setFont(Theme.BODY.deriveFont(Font.BOLD));

        JLabel userRole = new JLabel(user.getRole().getName());

        userRole.setForeground(Theme.MUTED);
        userRole.setFont(Theme.SMALL);

        userCard.add(userName);
        userCard.add(Box.createVerticalStrut(5));
        userCard.add(userRole);

        sidebar.add(userCard);

        sidebar.add(Box.createVerticalStrut(15));

        JButton logout = Theme.button(
                "Logout",
                Theme.DANGER
        );

        logout.setAlignmentX(Component.LEFT_ALIGNMENT);

        logout.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );

        logout.addActionListener(e -> logout());

        sidebar.add(logout);

        return sidebar;
    }

    private JButton createNavigationButton(Module module) {

        JButton button = new JButton(
                "   " + module.getLabel()
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45)
        );

        button.setPreferredSize(
                new Dimension(210, 45)
        );

        button.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        button.setFont(Theme.BODY);

        button.setForeground(Theme.MUTED);

        button.setBackground(Theme.SIDEBAR);

        button.setBorder(
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );

        button.setFocusPainted(false);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.addActionListener(e -> show(module));

        return button;
    }

    // =================================================
    // HEADER
    // =================================================

    private JPanel buildHeader() {

        JPanel header = new JPanel(
                new BorderLayout()
        );

        header.setBackground(Theme.CARD);

        header.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, Theme.BORDER
                        ),
                        new EmptyBorder(18, 28, 18, 28)
                )
        );

        pageTitle.setFont(Theme.HEADING);
        pageTitle.setForeground(Theme.TEXT);

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        right.setOpaque(false);

        JLabel indicator = new JLabel("●");

        indicator.setForeground(Theme.SUCCESS);

        JLabel userInfo = new JLabel(
                user.getFullName()
                        + "   |   "
                        + user.getRole().getName()
        );

        userInfo.setFont(Theme.BODY);
        userInfo.setForeground(Theme.MUTED);

        right.add(indicator);
        right.add(userInfo);

        header.add(pageTitle, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    // =================================================
    // PAGE MANAGEMENT
    // =================================================

    private void buildPages() {

        for (Module module : Module.values()) {

            if (!module.isVisibleTo(user)) {
                continue;
            }

            // Pages are already added when creating the sidebar.
            // This method is intentionally kept separate for clarity.
        }
    }

    private JPanel buildPage(Module module) {
        if (module == Module.PATIENTS) {
            return new PatientPanel(user, ctx.patientService());
        }
        if (module == Module.DOCTORS) {
            JPanel panel = new JPanel(new java.awt.BorderLayout());
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Doctors", new DoctorPanel(user, ctx.doctorService()));
            tabs.addTab("Departments",
                    new DepartmentPanel(user, ctx.departmentService(), ctx.doctorService()));
            panel.add(tabs, java.awt.BorderLayout.CENTER);
            return panel;
        }
        if (module == Module.OVERVIEW) {
            return new PlaceholderPanel(
                    "Welcome, " + user.getFullName(),
                    "Your CareFlow dashboard will appear here."
            );
        }
        if (module == Module.APPOINTMENTS) {
            return new AppointmentPanel(user,
                    ctx.appointmentService(),
                    ctx.patientService(),
                    ctx.doctorService());
        }
        return new PlaceholderPanel(
                module.getLabel(),
                "This module is not built yet."
        );
    }

    private void show(Module module) {

        if (!navButtons.containsKey(module)) {
            return;
        }

        cards.show(content, module.name());

        pageTitle.setText(module.getLabel());

        navButtons.forEach((m, button) -> {

            boolean active = m == module;

            button.setBackground(
                    active
                            ? Theme.SIDEBAR_ACTIVE
                            : Theme.SIDEBAR
            );

            button.setForeground(
                    active
                            ? Theme.ACCENT
                            : Theme.MUTED
            );

            button.setFont(
                    active
                            ? Theme.BODY.deriveFont(Font.BOLD)
                            : Theme.BODY
            );
        });
    }

    // =================================================
    // LOGOUT
    // =================================================

    private void logout() {

        int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.YES_OPTION) {

            new LoginFrame(ctx).setVisible(true);

            dispose();
        }
    }
}
