package hospital.gui;

import javax.swing.*;
import java.awt.*;

/** Temporary page for modules that are not built yet. Replace them one by one. */
public class PlaceholderPanel extends JPanel {
    public PlaceholderPanel(String title, String message) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);
        JLabel t = new JLabel(title);
        t.setFont(Theme.TITLE);
        t.setForeground(Theme.TEXT);
        JLabel m = new JLabel(message);
        m.setFont(Theme.BODY);
        m.setForeground(Theme.MUTED);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; add(t, c);
        c.gridy = 1; c.insets = new Insets(6, 0, 0, 0); add(m, c);
    }
}
