package hospital.gui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.*;

// Chic Acuity-inspired light-mode design tokens and reusable Swing helpers
public final class Theme {

    // --- Chic light palette ---
    public static final Color WORKSPACE_WHITE = new Color(0xFFFFFF); // main canvas
    public static final Color SIDEBAR_MIST    = new Color(0xF4F6F8); // light cool gray sidebar
    public static final Color HAIRLINE        = new Color(0xE2E6EA); // subtle borders

    public static final Color TOOLBAR_GRAY    = new Color(0xECEFF1); // utility buttons
    public static final Color MUTED_LABEL     = new Color(0x6B7280); // secondary text

    public static final Color INK_CHARCOAL    = new Color(0x1F2937); // primary dark text
    public static final Color ACTION_CHARCOAL = new Color(0x111827); // CTA button bg
    public static final Color DELETE_ROSE     = new Color(0xDC2626); // destructive / delete

    // Status / banners
    public static final Color MINT_BANNER     = new Color(0xD1FAE5); // soft mint
    public static final Color FOREST_RULE     = new Color(0x059669); // confirmation accent
    public static final Color PINE_ICON       = new Color(0x047857); // check icon
    public static final Color SAGE_INK        = new Color(0x065F46); // banner text

    public static final Color CREAM_WARNING   = new Color(0xFFFBEB); // soft cream
    public static final Color OLIVE_ALERT     = new Color(0xB45309); // warning accent

    // --- Aliases so existing panels stay consistent ---
    public static final Color SIDEBAR        = SIDEBAR_MIST;
    public static final Color SIDEBAR_ACTIVE = new Color(0xE5E7EB);
    public static final Color BACKGROUND     = WORKSPACE_WHITE;
    public static final Color CARD           = WORKSPACE_WHITE;
    public static final Color CARD_LIGHT     = new Color(0xF9FAFB);
    public static final Color PRIMARY        = ACTION_CHARCOAL;
    public static final Color ACCENT         = new Color(0x2563EB);
    public static final Color DANGER         = DELETE_ROSE;
    public static final Color SUCCESS        = FOREST_RULE;
    public static final Color TEXT           = INK_CHARCOAL;
    public static final Color WARNING        = OLIVE_ALERT;
    public static final Color MUTED          = MUTED_LABEL;
    public static final Color BORDER         = HAIRLINE;
    public static final Color INPUT          = WORKSPACE_WHITE;

    // Typography
    public static final Font MODULE_TITLE    = new Font("SansSerif", Font.BOLD, 21);
    public static final Font RECORD_TITLE    = new Font("SansSerif", Font.PLAIN, 19);
    public static final Font SECTION_HEADING = new Font("SansSerif", Font.BOLD, 14);
    public static final Font BODY            = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font CONTROL         = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font SMALL           = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font MICRO_LABEL     = new Font("SansSerif", Font.BOLD, 10);

    public static final Font TITLE   = MODULE_TITLE;
    public static final Font HEADING = SECTION_HEADING;

    private Theme() { }

    // High-emphasis Action Charcoal button
    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(bg.equals(TOOLBAR_GRAY) ? INK_CHARCOAL : WORKSPACE_WHITE);
        b.setFont(CONTROL.deriveFont(Font.BOLD));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton ctaButton(String text) {
        return button(text, ACTION_CHARCOAL);
    }

    // Neutral Toolbar Gray utility button
    public static JButton toolbarButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(TOOLBAR_GRAY);
        b.setForeground(INK_CHARCOAL);
        b.setFont(CONTROL);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // Plain-text destructive action
    public static JButton deleteLink(String text) {
        JButton b = new JButton(text);
        b.setForeground(DELETE_ROSE);
        b.setFont(CONTROL);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 6));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // Dismissible Mint confirmation banner
    public static JPanel mintBanner(String message, Runnable onClose) {
        JPanel banner = new JPanel(new BorderLayout(12, 0));
        banner.setBackground(MINT_BANNER);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, FOREST_RULE),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        JLabel icon = new JLabel("✓");
        icon.setFont(new Font("SansSerif", Font.BOLD, 15));
        icon.setForeground(PINE_ICON);
        icon.setVerticalAlignment(SwingConstants.TOP);

        JLabel text = new JLabel("<html>" + message + "</html>");
        text.setFont(BODY);
        text.setForeground(SAGE_INK);

        JButton close = new JButton("CLOSE");
        close.setFont(MICRO_LABEL);
        close.setForeground(INK_CHARCOAL);
        close.setContentAreaFilled(false);
        close.setBorderPainted(false);
        close.setFocusPainted(false);
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addActionListener(e -> {
            if (onClose != null) onClose.run();
            banner.setVisible(false);
        });

        banner.add(icon, BorderLayout.WEST);
        banner.add(text, BorderLayout.CENTER);
        banner.add(close, BorderLayout.EAST);
        return banner;
    }

    // Persistent Cream warning banner with optional inline action button
    public static JPanel creamBanner(String message, String actionLabel, Runnable onAction) {
        JPanel banner = new JPanel(new BorderLayout(12, 0));
        banner.setBackground(CREAM_WARNING);
        banner.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel icon = new JLabel("−");
        icon.setFont(new Font("SansSerif", Font.BOLD, 14));
        icon.setForeground(OLIVE_ALERT);

        JLabel text = new JLabel("<html>" + message + "</html>");
        text.setFont(BODY);
        text.setForeground(INK_CHARCOAL);

        banner.add(icon, BorderLayout.WEST);
        banner.add(text, BorderLayout.CENTER);
        if (actionLabel != null && onAction != null) {
            JButton btn = ctaButton(actionLabel);
            btn.addActionListener(e -> onAction.run());
            banner.add(btn, BorderLayout.EAST);
        }
        return banner;
    }

    public static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    public static void styleInput(JComponent component) {
        component.setBackground(WORKSPACE_WHITE);
        component.setForeground(INK_CHARCOAL);
        component.setFont(BODY);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xDDDDDD)),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
    }

    public static void styleTable(JTable table) {
        table.setBackground(WORKSPACE_WHITE);
        table.setForeground(INK_CHARCOAL);
        table.setFont(BODY);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setGridColor(HAIRLINE);
        table.setSelectionBackground(new Color(0xDBEAFE)); // soft blue selection
        table.setSelectionForeground(INK_CHARCOAL);
        JTableHeader h = table.getTableHeader();
        h.setBackground(WORKSPACE_WHITE);
        h.setForeground(MUTED_LABEL);
        h.setFont(MICRO_LABEL);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, HAIRLINE));
    }

    public static JLabel microLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(MICRO_LABEL);
        l.setForeground(MUTED_LABEL);
        return l;
    }
}