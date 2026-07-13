package it.uniba.stressaware.gui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Centralizza la palette dark, i font e i factory method
 * per i componenti con stile moderno.
 */
public class ModernTheme {

    // ─── Palette ────────────────────────────────────────────────
    public static final Color BG_DARK      = new Color(0xF6F8FA);
    public static final Color BG_CARD      = new Color(0xFFFFFF);
    public static final Color BG_INPUT     = new Color(0xFFFFFF);
    public static final Color BORDER       = new Color(0xD0D7DE);
    public static final Color BORDER_INPUT = new Color(0xA4B2C1);
    public static final Color ACCENT       = new Color(0x0969DA);
    public static final Color ACCENT_HOV   = new Color(0x0550AE);
    public static final Color GREEN        = new Color(0x1A7F37);
    public static final Color YELLOW       = new Color(0x9A6700);
    public static final Color RED          = new Color(0xCF222E);
    public static final Color TEXT_PRI     = new Color(0x24292F);
    public static final Color TEXT_SEC     = new Color(0x57606A);

    // ─── Font ───────────────────────────────────────────────────
    public static Font font(int style, float size) {
        return new Font("Segoe UI", style, (int) size);
    }

    // ─── Bottone primario (accent) ───────────────────────────────
    public static JButton accentButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover() ? ACCENT_HOV : ACCENT;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(font(Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(170, 40));
        return btn;
    }

    // ─── Bottone secondario (ghost) ──────────────────────────────
    public static JButton ghostButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(0xF3F4F6));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(TEXT_PRI);
        btn.setFont(font(Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(170, 40));
        return btn;
    }

    // ─── Card con bordo arrotondato ──────────────────────────────
    public static JPanel card() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        return p;
    }

    // ─── Stile per JTextArea ─────────────────────────────────────
    public static void styleTextArea(JTextArea ta) {
        ta.setBackground(BG_INPUT);
        ta.setForeground(TEXT_PRI);
        ta.setCaretColor(TEXT_PRI);
        ta.setFont(font(Font.PLAIN, 14));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        ta.setSelectionColor(new Color(0x0969DA, true));
    }

    // ─── Stile per JScrollPane ───────────────────────────────────
    public static void styleScrollPane(JScrollPane sp) {
        sp.getViewport().setBackground(BG_INPUT);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_INPUT, 1));
        sp.setBackground(BG_INPUT);
        sp.getVerticalScrollBar().setBackground(BG_DARK);
        sp.getHorizontalScrollBar().setBackground(BG_DARK);
    }

    // ─── Colore in base allo score ───────────────────────────────
    public static Color stressColor(int score) {
        if (score <= 3) return GREEN;
        if (score <= 6) return YELLOW;
        return RED;
    }
}
