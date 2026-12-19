package hospital.gui;

import hospital.AppContext;
import hospital.exception.HospitalException;
import hospital.model.User;
import hospital.security.RoleFactory;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Admin user management screen
public class UsersPanel extends JPanel {
    private final User user;
    private final AppContext ctx;

    private final JPanel bannerSlot = new JPanel(new BorderLayout());
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Username", "Full Name", "Role", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public UsersPanel(User user, AppContext ctx) {
        this.user = user;
        this.ctx = ctx;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.WORKSPACE_WHITE);
        setBorder(Theme.padding(22, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("System Users");
        title.setFont(Theme.SECTION_HEADING);
        title.setForeground(Theme.INK_CHARCOAL);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);
        JButton addBtn    = Theme.ctaButton("+ Add User");
        JButton roleBtn   = Theme.toolbarButton("Change Role");
        JButton toggleBtn = Theme.toolbarButton("Activate / Deactivate");

        addBtn.addActionListener(e -> onAdd());
        roleBtn.addActionListener(e -> onChangeRole());
        toggleBtn.addActionListener(e -> onToggleActive());

        actions.add(addBtn);
        actions.add(roleBtn);
        actions.add(toggleBtn);
        top.add(title, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);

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
        refresh();
    }

    private void refresh() {
        model.setRowCount(0);
        for (User u : ctx.userRepo().findAll()) {
            model.addRow(new Object[]{
                    u.getUsername(), u.getFullName(), u.getRole().getName(), u.isActive() ? "Active" : "Inactive"
            });
        }
    }

    private void onAdd() {
        JTextField uname = new JTextField();
        JPasswordField pass = new JPasswordField();
        JTextField fname = new JTextField();
        JComboBox<String> role = new JComboBox<>(RoleFactory.roleNames().toArray(new String[0]));
        JPanel p = new JPanel(new GridLayout(4, 2, 8, 8));
        p.add(new JLabel("Username")); p.add(uname);
        p.add(new JLabel("Password")); p.add(pass);
        p.add(new JLabel("Full Name")); p.add(fname);
        p.add(new JLabel("Role")); p.add(role);
        if (JOptionPane.showConfirmDialog(this, p, "Add User", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            User created = ctx.authService().createUser(user, uname.getText(), new String(pass.getPassword()),
                    fname.getText(), String.valueOf(role.getSelectedItem()));
            showBanner(true, "User " + created.getUsername() + " created.");
            refresh();
        } catch (HospitalException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onChangeRole() {
        String uname = selectedUsername();
        if (uname == null) return;
        String[] roles = RoleFactory.roleNames().toArray(new String[0]);
        String chosen = (String) JOptionPane.showInputDialog(this, "New role for " + uname + ":",
                "Change Role", JOptionPane.PLAIN_MESSAGE, null, roles, roles[0]);
        if (chosen == null) return;
        try {
            ctx.authService().changeRole(user, uname, RoleFactory.fromName(chosen));
            showBanner(true, "Role updated for " + uname + ".");
            refresh();
        } catch (HospitalException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private void onToggleActive() {
        String uname = selectedUsername();
        if (uname == null) return;
        User target = ctx.userRepo().findByUsername(uname);
        if (target == null) return;
        try {
            ctx.authService().setUserActive(user, uname, !target.isActive());
            showBanner(true, "Updated status for " + uname + ".");
            refresh();
        } catch (HospitalException ex) {
            showBanner(false, ex.getMessage());
        }
    }

    private String selectedUsername() {
        int row = table.getSelectedRow();
        if (row < 0) { showBanner(false, "Select a user first."); return null; }
        return String.valueOf(model.getValueAt(row, 0));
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
