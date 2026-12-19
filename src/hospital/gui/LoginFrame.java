package hospital.gui;

import hospital.exception.HospitalException;
import hospital.model.User;
import hospital.AppContext;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import hospital.security.RoleFactory;

/**
 * Presentation only: reads the fields, calls AuthService, shows the result. No
 * business rules here.
 */
public class LoginFrame extends JFrame {
    private final AppContext ctx;
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JLabel error = new JLabel(" ");
    private final JComboBox<String> roleBox = new JComboBox<>(RoleFactory.roleNames().toArray(new String[0]));

    public LoginFrame(AppContext ctx) {
        super("CareFlow - Login");
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(780, 460);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        add(buildBrandPanel());
        add(buildFormPanel());
    }

    private JPanel buildBrandPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.SIDEBAR_MIST);
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.HAIRLINE));
        JLabel name = new JLabel("CareFlow");
        name.setFont(Theme.MODULE_TITLE.deriveFont(34f));
        name.setForeground(Theme.INK_CHARCOAL);
        JLabel sub = new JLabel("HOSPITAL MANAGEMENT SYSTEM");
        sub.setFont(Theme.MICRO_LABEL);
        sub.setForeground(Theme.MUTED_LABEL);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 0;
        p.add(name, c);
        c.gridy = 1;
        c.insets = new Insets(6, 0, 0, 0);
        p.add(sub, c);
        return p;
    }

    private JPanel buildFormPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Sign in");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);

        JLabel uLabel = label("Username", username);
        JLabel pLabel = label("Password", password);
        JLabel rLabel = label("Sign in as", roleBox);

        JCheckBox show = new JCheckBox("Show password");
        show.setOpaque(false);
        char defaultEcho = password.getEchoChar();
        show.addActionListener(e -> password.setEchoChar(show.isSelected() ? (char) 0 : defaultEcho));

        error.setForeground(Theme.DANGER);
        error.setFont(Theme.BODY);

        JButton login = Theme.button("Login", Theme.PRIMARY);
        login.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(login); // Enter key submits

        JLabel hint = new JLabel("<html>Demo: admin / admin123</html>");
        hint.setFont(Theme.BODY.deriveFont(11f));
        hint.setForeground(Theme.MUTED);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        c.gridy = row++;
        c.insets = new Insets(0, 0, 18, 0);
        p.add(title, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 4, 0);
        p.add(uLabel, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 12, 0);
        p.add(username, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 4, 0);
        p.add(pLabel, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 4, 0);
        p.add(password, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 12, 0);
        p.add(show, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 4, 0);
        p.add(rLabel, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 8, 0);
        p.add(roleBox, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 8, 0);
        p.add(error, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 10, 0);
        p.add(login, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 0, 0);
        p.add(hint, c);
        return p;
    }

    private JLabel label(String text, JComponent field) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.BODY.deriveFont(Font.BOLD));
        l.setForeground(Theme.TEXT);
        l.setLabelFor(field);
        field.getAccessibleContext().setAccessibleName(text);
        return l;
    }

    private void attemptLogin() {
        String user = username.getText().trim();
        char[] pw = password.getPassword();
        try {
            // ordinary validation first (no exception needed for an empty field)
            if (user.isEmpty() || pw.length == 0) {
                error.setText("Please enter both username and password.");
                return;
            }
            User logged = ctx.authService().login(user, new String(pw), (String) roleBox.getSelectedItem());
            new MainFrame(logged, ctx).setVisible(true);
            dispose();
        } catch (HospitalException ex) {
            error.setText(ex.getMessage());
            password.setText("");
            password.requestFocusInWindow();
        } finally {
            Arrays.fill(pw, '0');
        }

    }
}
