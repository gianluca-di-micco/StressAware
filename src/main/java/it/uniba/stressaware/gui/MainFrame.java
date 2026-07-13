package it.uniba.stressaware.gui;

import it.uniba.stressaware.service.CsvManager;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTextArea inputArea;
    private JScrollPane inputScroll;

    private JLabel timestampLabel;
    private JLabel levelLabel;
    private JLabel scoreLabel;
    private JLabel categoryLabel;
    private JProgressBar stressBar;

    private JTextArea adviceArea;
    private JScrollPane adviceScroll;
    private JTextArea indicatorsArea;
    private JScrollPane indicatorsScroll;

    private JButton analyzeButton;
    private JButton dashboardButton;
    private JButton exitButton;

    public MainFrame() {

        setTitle("StressAware");
        setSize(850, 880); // Finestra più grande
        setResizable(true); // Rende la finestra ridimensionabile
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        buildGUI();

        dashboardButton.addActionListener(e -> StressChartFrame.showDashboard());
        exitButton.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    private void buildGUI() {

        getContentPane().setBackground(ModernTheme.BG_DARK);
        setLayout(new BorderLayout(0, 0));

        //----------------------------
        // Header
        //----------------------------

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ModernTheme.BG_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ModernTheme.BORDER),
                BorderFactory.createEmptyBorder(18, 28, 18, 28)
        ));

        JLabel title = new JLabel("\uD83E\uDDE0  StressAware");
        title.setFont(ModernTheme.font(Font.BOLD, 26));
        title.setForeground(ModernTheme.TEXT_PRI);

        JLabel subtitle = new JLabel("Analisi del tuo benessere emotivo");
        subtitle.setFont(ModernTheme.font(Font.PLAIN, 13));
        subtitle.setForeground(ModernTheme.TEXT_SEC);

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        //----------------------------
        // Centro (scrollabile)
        //----------------------------

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(ModernTheme.BG_DARK);
        center.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 12, 0);

        // --- Card input ---
        JPanel inputCard = ModernTheme.card();
        inputCard.setLayout(new BorderLayout(0, 6));
        inputCard.setPreferredSize(new Dimension(760, 150)); // Area di input più grande

        JLabel inputLabel = new JLabel("Come ti senti oggi?");
        inputLabel.setFont(ModernTheme.font(Font.BOLD, 14));
        inputLabel.setForeground(ModernTheme.TEXT_PRI);
        inputCard.add(inputLabel, BorderLayout.NORTH);

        inputArea = new JTextArea(5, 50); // Più righe e colonne
        ModernTheme.styleTextArea(inputArea);

        inputScroll = new JScrollPane(inputArea);
        ModernTheme.styleScrollPane(inputScroll);
        inputCard.add(inputScroll, BorderLayout.CENTER);

        final String placeholder = "Esempio: Oggi mi sono svegliato stanco, ho studiato per 5 ore e sono stressato per l'esame...";
        inputArea.setText(placeholder);
        inputArea.setForeground(ModernTheme.TEXT_SEC);

        inputArea.addFocusListener(new java.awt.event.FocusListener() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                inputScroll.setBorder(BorderFactory.createLineBorder(ModernTheme.ACCENT, 2));
                if (inputArea.getText().equals(placeholder)) {
                    inputArea.setText("");
                    inputArea.setForeground(ModernTheme.TEXT_PRI);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                inputScroll.setBorder(BorderFactory.createLineBorder(ModernTheme.BORDER_INPUT, 1));
                if (inputArea.getText().trim().isEmpty()) {
                    inputArea.setText(placeholder);
                    inputArea.setForeground(ModernTheme.TEXT_SEC);
                }
            }
        });

        center.add(inputCard, gbc);

        // --- Bottone Analizza ---
        gbc.gridy++;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(4, 0, 14, 0);
        analyzeButton = ModernTheme.accentButton("\u26A1  Analizza");
        center.add(analyzeButton, gbc);

        // --- Card Risultati (Metriche + Progress Bar) ---
        gbc.gridy++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 12, 0);

        JPanel resultsCard = ModernTheme.card();
        resultsCard.setLayout(new BorderLayout(0, 8));
        resultsCard.setPreferredSize(new Dimension(760, 160));

        // Timestamp top-right
        timestampLabel = new JLabel();
        timestampLabel.setFont(ModernTheme.font(Font.PLAIN, 11));
        timestampLabel.setForeground(ModernTheme.TEXT_SEC);
        timestampLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        // Subpanel per le label (in orizzontale)
        JPanel labelsPanel = new JPanel(new BorderLayout(0, 4));
        labelsPanel.setOpaque(false);

        JPanel metricRow = new JPanel(new GridLayout(1, 3, 16, 0));
        metricRow.setOpaque(false);

        levelLabel   = new JLabel("Livello di stress:  \u2014");
        scoreLabel   = new JLabel("Score:  \u2014");
        categoryLabel = new JLabel("Categoria:  \u2014");

        styleResultLabel(levelLabel);
        styleResultLabel(scoreLabel);
        styleResultLabel(categoryLabel);

        metricRow.add(levelLabel);
        metricRow.add(scoreLabel);
        metricRow.add(categoryLabel);

        labelsPanel.add(timestampLabel, BorderLayout.NORTH);
        labelsPanel.add(metricRow, BorderLayout.CENTER);
        resultsCard.add(labelsPanel, BorderLayout.NORTH);

        // Subpanel per progress bar
        JPanel progressPanel = new JPanel(new BorderLayout(0, 4));
        progressPanel.setOpaque(false);

        JLabel stressTitle = new JLabel("Intensit\u00e0 dello stress");
        stressTitle.setFont(ModernTheme.font(Font.BOLD, 12));
        stressTitle.setForeground(ModernTheme.TEXT_SEC);
        progressPanel.add(stressTitle, BorderLayout.NORTH);

        stressBar = new JProgressBar(0, 10) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                // Background track
                g2.setColor(ModernTheme.BG_DARK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                // Fill
                int fillW = (int) ((double) getValue() / getMaximum() * getWidth());
                if (fillW > 0) {
                    g2.setColor(getForeground());
                    g2.fillRoundRect(0, 0, fillW, getHeight(), getHeight(), getHeight());
                }
                // Text
                if (isStringPainted()) {
                    g2.setColor(ModernTheme.TEXT_PRI);
                    g2.setFont(ModernTheme.font(Font.BOLD, 11));
                    FontMetrics fm = g2.getFontMetrics();
                    String s = getString();
                    int tx = (getWidth() - fm.stringWidth(s)) / 2;
                    int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                    g2.drawString(s, tx, ty);
                }
                g2.dispose();
            }
        };
        stressBar.setValue(0);
        stressBar.setStringPainted(true);
        stressBar.setString("0 / 10");
        stressBar.setPreferredSize(new Dimension(Integer.MAX_VALUE, 26));
        stressBar.setForeground(ModernTheme.GREEN);
        stressBar.setBorderPainted(false);
        stressBar.setBackground(ModernTheme.BG_DARK);
        stressBar.setOpaque(false);

        progressPanel.add(stressBar, BorderLayout.CENTER);
        resultsCard.add(progressPanel, BorderLayout.CENTER);

        center.add(resultsCard, gbc);

        // --- Card Indicatori Linguistici ---
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);

        JPanel indicatorsCard = ModernTheme.card();
        indicatorsCard.setLayout(new BorderLayout(0, 6));
        indicatorsCard.setPreferredSize(new Dimension(760, 130)); // Più spazio per indicatori

        JLabel indicatorsLabel = new JLabel("🔍  Indicatori rilevati");
        indicatorsLabel.setFont(ModernTheme.font(Font.BOLD, 14));
        indicatorsLabel.setForeground(ModernTheme.ACCENT);
        indicatorsCard.add(indicatorsLabel, BorderLayout.NORTH);

        indicatorsArea = new JTextArea(4, 50);
        indicatorsArea.setEditable(false);
        ModernTheme.styleTextArea(indicatorsArea);
        indicatorsArea.setText("Nessun indicatore disponibile");

        indicatorsScroll = new JScrollPane(indicatorsArea);
        ModernTheme.styleScrollPane(indicatorsScroll);
        indicatorsCard.add(indicatorsScroll, BorderLayout.CENTER);

        center.add(indicatorsCard, gbc);

        // --- Card Raccomandazioni ---
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);

        JPanel adviceCard = ModernTheme.card();
        adviceCard.setLayout(new BorderLayout(0, 6));
        adviceCard.setPreferredSize(new Dimension(760, 200)); // Molto più spazio per raccomandazioni

        JLabel adviceLabel = new JLabel("\uD83D\uDCA1  Raccomandazioni");
        adviceLabel.setFont(ModernTheme.font(Font.BOLD, 14));
        adviceLabel.setForeground(ModernTheme.ACCENT);
        adviceCard.add(adviceLabel, BorderLayout.NORTH);

        adviceArea = new JTextArea(7, 50);
        adviceArea.setEditable(false);
        ModernTheme.styleTextArea(adviceArea);

        adviceScroll = new JScrollPane(adviceArea);
        ModernTheme.styleScrollPane(adviceScroll);
        adviceCard.add(adviceScroll, BorderLayout.CENTER);

        center.add(adviceCard, gbc);

        // --- Footer (pulsanti Andamento e Esci) ---
        gbc.gridy++;
        gbc.insets = new Insets(24, 0, 16, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        footer.setBackground(ModernTheme.BG_CARD);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ModernTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 0, 12, 0)
        ));

        dashboardButton = ModernTheme.ghostButton("\uD83D\uDCC8  Andamento");
        exitButton = ModernTheme.ghostButton("\u2715  Esci");
        exitButton.setForeground(ModernTheme.RED);

        footer.add(dashboardButton);
        footer.add(exitButton);
        center.add(footer, gbc);

        // Aggiungi JScrollPane generale al centro (solo verticale)
        JScrollPane centerScrollPane = new JScrollPane(center);
        centerScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        centerScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        centerScrollPane.setBorder(BorderFactory.createEmptyBorder());
        centerScrollPane.getViewport().setBackground(ModernTheme.BG_DARK);
        add(centerScrollPane, BorderLayout.CENTER);
    }

    private void styleResultLabel(JLabel label) {
        label.setFont(ModernTheme.font(Font.PLAIN, 14));
        label.setForeground(ModernTheme.TEXT_SEC);
    }

    //==================================================
    // Getter pulsanti
    //==================================================

    public JButton getAnalyzeButton() {
        return analyzeButton;
    }

    public JButton getDashboardButton() {
        return dashboardButton;
    }

    public JButton getExitButton() {
        return exitButton;
    }

    //==================================================
    // Input
    //==================================================

    public String getInputText() {
        final String placeholder = "Esempio: Oggi mi sono svegliato stanco, ho studiato per 5 ore e sono stressato per l'esame...";
        String text = inputArea.getText();
        if (text.equals(placeholder)) {
            return "";
        }
        return text;
    }

    public void clearInput() {
        final String placeholder = "Esempio: Oggi mi sono svegliato stanco, ho studiato per 5 ore e sono stressato per l'esame...";
        inputArea.setText(placeholder);
        inputArea.setForeground(ModernTheme.TEXT_SEC);
    }

    //==================================================
    // Aggiornamento risultati
    //==================================================

    public void setStressLevel(String level) {

        if (level == null || level.isBlank()) {
            level = "BASSO";
        }

        level = level.toUpperCase();

        String emoji;
        switch (level) {
            case "BASSO":    emoji = "\uD83D\uDFE2 "; break;  // 🟢
            case "MEDIO":    emoji = "\uD83D\uDFE1 "; break;  // 🟡
            case "ALTO":     emoji = "\uD83D\uDD34 "; break;  // 🔴
            case "INCERTO":  emoji = "⚪ ";            break;  // ⚪
            default:         emoji = "";
        }

        levelLabel.setText(emoji + level);
        levelLabel.setFont(ModernTheme.font(Font.BOLD, 15));

        switch (level) {
            case "BASSO":
                levelLabel.setForeground(ModernTheme.GREEN);
                break;
            case "MEDIO":
                levelLabel.setForeground(ModernTheme.YELLOW);
                break;
            case "ALTO":
                levelLabel.setForeground(ModernTheme.RED);
                break;
            case "INCERTO":
                levelLabel.setForeground(ModernTheme.TEXT_SEC);
                break;
            default:
                levelLabel.setForeground(ModernTheme.TEXT_PRI);
        }
    }

    public void setTimestamp(String ts) {
        if (ts != null && timestampLabel != null) {
            timestampLabel.setText("\uD83D\uDD50 " + ts);
        }
    }

    public void setStressScore(int score) {

        scoreLabel.setText("Score:  " + score);
        scoreLabel.setFont(ModernTheme.font(Font.BOLD, 14));
        scoreLabel.setForeground(ModernTheme.stressColor(score));

        stressBar.setValue(score);
        stressBar.setString(score + " / 10");
        stressBar.setForeground(ModernTheme.stressColor(score));
    }

    public void setCategory(String category) {
        categoryLabel.setText("Categoria:  " + category);
    }

    public void setAdvice(String advice) {
        adviceArea.setText(advice);
    }

    public void setIndicators(java.util.List<String> indicators) {
        if (indicators == null || indicators.isEmpty()) {
            indicatorsArea.setText("Nessun indicatore disponibile");
        } else {
            String text = "";
            for (int i = 0; i < indicators.size(); i++) {
                text += (i + 1) + ". " + indicators.get(i) + "\n";
            }
            indicatorsArea.setText(text);
        }
    }

    // Metodi per gestire le scrollbar
    public int getInputVerticalScrollPosition() {
        if (inputScroll != null) {
            return inputScroll.getVerticalScrollBar().getValue();
        }
        return 0;
    }

    public void setInputVerticalScrollPosition(int position) {
        if (inputScroll != null) {
            inputScroll.getVerticalScrollBar().setValue(position);
        }
    }

    public int getIndicatorsVerticalScrollPosition() {
        if (indicatorsScroll != null) {
            return indicatorsScroll.getVerticalScrollBar().getValue();
        }
        return 0;
    }

    public void setIndicatorsVerticalScrollPosition(int position) {
        if (indicatorsScroll != null) {
            indicatorsScroll.getVerticalScrollBar().setValue(position);
        }
    }

    public int getAdviceVerticalScrollPosition() {
        if (adviceScroll != null) {
            return adviceScroll.getVerticalScrollBar().getValue();
        }
        return 0;
    }

    public void setAdviceVerticalScrollPosition(int position) {
        if (adviceScroll != null) {
            adviceScroll.getVerticalScrollBar().setValue(position);
        }
    }
}
