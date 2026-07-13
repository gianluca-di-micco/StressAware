package it.uniba.stressaware.gui;

import it.uniba.stressaware.service.CsvManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Panel on the right side of the Dashboard that shows the analysis
 * history as scrollable cards, newest first.
 */
public class HistoryListPanel extends JPanel {

    private final JPanel listPanel;

    public HistoryListPanel() {

        setLayout(new BorderLayout());
        setBackground(ModernTheme.BG_DARK);
        setMinimumSize(new Dimension(240, 0));
        setPreferredSize(new Dimension(320, 0));

        // Header
        JLabel header = new JLabel("\uD83D\uDCC4  Storico analisi");
        header.setFont(ModernTheme.font(Font.BOLD, 15));
        header.setForeground(ModernTheme.TEXT_PRI);
        header.setBackground(ModernTheme.BG_CARD);
        header.setOpaque(true);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 1, 0, ModernTheme.BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        add(header, BorderLayout.NORTH);

        // List container (scrollable)
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(ModernTheme.BG_DARK);
        listPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, ModernTheme.BORDER));
        scroll.getViewport().setBackground(ModernTheme.BG_DARK);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        add(scroll, BorderLayout.CENTER);

        loadHistory();
    }

    /** Refreshes the panel from history.csv. */
    public void loadHistory() {

        listPanel.removeAll();

        List<String[]> records = CsvManager.loadRecords();

        if (records.isEmpty()) {
            JLabel empty = new JLabel("Nessuna analisi registrata.");
            empty.setFont(ModernTheme.font(Font.ITALIC, 12));
            empty.setForeground(ModernTheme.TEXT_SEC);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            empty.setBorder(new EmptyBorder(20, 0, 0, 0));
            listPanel.add(empty);
        } else {
            for (String[] rec : records) {
                listPanel.add(buildCard(rec));
                listPanel.add(Box.createVerticalStrut(8));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel buildCard(String[] rec) {

        String timestamp = rec.length > 0 ? rec[0] : "\u2014";
        int score = 0;
        try { score = Integer.parseInt(rec[1].trim()); } catch (Exception ignored) {}
        String level = rec.length > 2 ? rec[2].trim().toUpperCase() : "\u2014";

        String emoji;
        Color levelColor;
        switch (level) {
            case "BASSO":  emoji = "\uD83D\uDFE2"; levelColor = ModernTheme.GREEN;  break;
            case "MEDIO":  emoji = "\uD83D\uDFE1"; levelColor = ModernTheme.YELLOW; break;
            case "ALTO":   emoji = "\uD83D\uDD34"; levelColor = ModernTheme.RED;    break;
            default:       emoji = "\u26AA";        levelColor = ModernTheme.TEXT_SEC;
        }

        final int finalScore = score;
        final Color finalLevelColor = levelColor;

        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            boolean hovered = false;
            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true; repaint(); }
                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) { hovered = false; repaint(); }
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        showDetailsDialog(rec, finalLevelColor);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ModernTheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                if (hovered) {
                    g2.setColor(new Color(255, 255, 255, 15));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                }
                g2.setColor(ModernTheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(12, 14, 12, 14));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Top row: emoji + level
        JLabel levelLabel = new JLabel(emoji + "  " + level);
        levelLabel.setFont(ModernTheme.font(Font.BOLD, 14));
        levelLabel.setForeground(finalLevelColor);

        // Timestamp
        JLabel tsLabel = new JLabel(timestamp);
        tsLabel.setFont(ModernTheme.font(Font.PLAIN, 10));
        tsLabel.setForeground(ModernTheme.TEXT_SEC);
        tsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Score label
        JLabel scoreLabel = new JLabel("Score: " + finalScore + " / 10");
        scoreLabel.setFont(ModernTheme.font(Font.PLAIN, 12));
        scoreLabel.setForeground(ModernTheme.TEXT_SEC);

        // Mini stress bar
        JProgressBar miniBar = new JProgressBar(0, 10) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ModernTheme.BG_DARK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                int fillW = (int) ((double) getValue() / getMaximum() * getWidth());
                if (fillW > 0) {
                    g2.setColor(getForeground());
                    g2.fillRoundRect(0, 0, fillW, getHeight(), getHeight(), getHeight());
                }
                g2.dispose();
            }
        };
        miniBar.setValue(finalScore);
        miniBar.setForeground(ModernTheme.stressColor(finalScore));
        miniBar.setBackground(ModernTheme.BG_DARK);
        miniBar.setBorderPainted(false);
        miniBar.setOpaque(false);
        miniBar.setPreferredSize(new Dimension(Integer.MAX_VALUE, 10));
        miniBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));

        // Vertical layout for card content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.add(levelLabel);
        contentPanel.add(Box.createVerticalStrut(4));
        contentPanel.add(tsLabel);
        contentPanel.add(Box.createVerticalStrut(6));
        contentPanel.add(scoreLabel);
        contentPanel.add(Box.createVerticalStrut(6));
        contentPanel.add(miniBar);

        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private void showDetailsDialog(String[] rec, Color levelColor) {
        String timestamp = rec.length > 0 ? rec[0] : "\u2014";
        String scoreStr = rec.length > 1 ? rec[1] : "?";
        String level = rec.length > 2 ? rec[2] : "\u2014";
        String category = rec.length > 3 ? rec[3] : "N/A";
        String text = rec.length > 4 ? rec[4] : "Nessun testo associato.";
        String advice = rec.length > 5 ? rec[5] : "Nessun consiglio disponibile.";

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Dettagli Analisi", true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(ModernTheme.BG_DARK);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(ModernTheme.BG_DARK);
        content.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Header (Level + Score)
        JLabel headerLabel = new JLabel(level + " - Score: " + scoreStr + "/10");
        headerLabel.setFont(ModernTheme.font(Font.BOLD, 22));
        headerLabel.setForeground(levelColor);
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Category and Timestamp
        JLabel subLabel = new JLabel(category + " \u2022 " + timestamp);
        subLabel.setFont(ModernTheme.font(Font.PLAIN, 14));
        subLabel.setForeground(ModernTheme.TEXT_SEC);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Text area for phrase
        JTextArea textArea = new JTextArea(text);
        textArea.setFont(ModernTheme.font(Font.ITALIC, 16));
        textArea.setForeground(ModernTheme.TEXT_PRI);
        textArea.setBackground(ModernTheme.BG_CARD);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernTheme.BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));
        textArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Text area for advice
        JTextArea adviceArea = new JTextArea(advice);
        adviceArea.setFont(ModernTheme.font(Font.PLAIN, 15));
        adviceArea.setForeground(ModernTheme.TEXT_PRI);
        adviceArea.setBackground(ModernTheme.BG_CARD);
        adviceArea.setLineWrap(true);
        adviceArea.setWrapStyleWord(true);
        adviceArea.setEditable(false);
        adviceArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernTheme.BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));
        adviceArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel textTitle = new JLabel("FRASE ANALIZZATA");
        textTitle.setFont(ModernTheme.font(Font.BOLD, 12));
        textTitle.setForeground(ModernTheme.TEXT_SEC);
        textTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel adviceTitle = new JLabel("CONSIGLI DELL'AGENTE");
        adviceTitle.setFont(ModernTheme.font(Font.BOLD, 12));
        adviceTitle.setForeground(ModernTheme.TEXT_SEC);
        adviceTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(headerLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(subLabel);
        content.add(Box.createVerticalStrut(24));
        content.add(textTitle);
        content.add(Box.createVerticalStrut(8));
        content.add(textArea);
        content.add(Box.createVerticalStrut(24));
        content.add(adviceTitle);
        content.add(Box.createVerticalStrut(8));
        content.add(adviceArea);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(ModernTheme.BG_DARK);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        dialog.add(scroll, BorderLayout.CENTER);

        JButton closeBtn = new JButton("Chiudi");
        closeBtn.setFocusPainted(false);
        closeBtn.setBackground(ModernTheme.BG_CARD);
        closeBtn.setForeground(ModernTheme.TEXT_PRI);
        closeBtn.setFont(ModernTheme.font(Font.BOLD, 14));
        closeBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ModernTheme.BORDER),
            new EmptyBorder(8, 16, 8, 16)
        ));
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> dialog.dispose());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 16));
        bottomPanel.setBackground(ModernTheme.BG_DARK);
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ModernTheme.BORDER));
        bottomPanel.add(closeBtn);

        dialog.add(bottomPanel, BorderLayout.SOUTH);

        dialog.setSize(600, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}