
package hospital.gui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public final class Theme {

    // Main colors
    public static final Color SIDEBAR = new Color(0x101B2B);
    public static final Color SIDEBAR_ACTIVE = new Color(0x183B48);

    public static final Color BACKGROUND = new Color(0x0B1220);
    public static final Color CARD = new Color(0x151F30);
    public static final Color CARD_LIGHT = new Color(0x1C293B);

    public static final Color PRIMARY = new Color(0x16B8A6);
    public static final Color ACCENT = new Color(0x25C9B7);

    public static final Color DANGER = new Color(0xF16B72);
    public static final Color SUCCESS = new Color(0x38C995);
    public static final Color TEXT    = new Color(0x7A8FBC);
    public static final Color WARNING = new Color(0xE0A030);
    public static final Color MUTED = new Color(0x0A2345);
    public static final Color BORDER = new Color(0x29374A);
    public static final Color INPUT = new Color(0x101A29);

    // Fonts
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 26);

    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 16);

    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 13);

    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 11);

    private Theme() {
    }

    public static JButton button(String text, Color bg) {
        JButton button = new JButton(text);

        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFont(BODY.deriveFont(Font.BOLD));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(11, 18, 11, 18));

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return button;
    }

    public static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(
                top, left, bottom, right);
    }

    public static void styleInput(JComponent component) {
        component.setBackground(INPUT);
        component.setForeground(TEXT);
        component.setFont(BODY);
        component.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }
}
