package it.uniba.stressaware.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final JLabel analysesLabel     = new JLabel();
    private final JLabel averageLabel      = new JLabel();
    private final JLabel currentScoreLabel = new JLabel();
    private final JLabel currentLevelLabel = new JLabel();
    private final JLabel trendLabel        = new JLabel();

    public DashboardPanel() {

        setBackground(ModernTheme.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ModernTheme.BORDER),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));
        setLayout(new GridLayout(1, 5, 12, 0));

        add(createStatCard("\uD83D\uDD22  Analisi",       analysesLabel));
        add(createStatCard("\uD83D\uDCC8  Stress medio",  averageLabel));
        add(createStatCard("\uD83C\uDFAF  Ultimo score",  currentScoreLabel));
        add(createStatCard("\uD83C\uDF21  Livello",       currentLevelLabel));
        add(createStatCard("\uD83D\uDCC9  Trend",         trendLabel));
    }

    private JPanel createStatCard(String title, JLabel valueLabel) {

        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(ModernTheme.BG_INPUT);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(ModernTheme.font(Font.PLAIN, 12));
        titleLabel.setForeground(ModernTheme.TEXT_SEC);

        valueLabel.setFont(ModernTheme.font(Font.BOLD, 20));
        valueLabel.setForeground(ModernTheme.TEXT_PRI);
        valueLabel.setText("\u2014");

        card.add(titleLabel,  BorderLayout.NORTH);
        card.add(valueLabel,  BorderLayout.CENTER);
        return card;
    }

    public void updateData(List<Integer> scores,
                           int currentScore,
                           String currentLevel,
                           String trend) {

        analysesLabel.setText(String.valueOf(scores.size()));

        double average = scores.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);

        averageLabel.setText(String.format("%.1f", average));
        averageLabel.setForeground(ModernTheme.stressColor((int) Math.round(average)));

        currentScoreLabel.setText(String.valueOf(currentScore));
        currentScoreLabel.setForeground(ModernTheme.stressColor(currentScore));

        String lvl = (currentLevel != null) ? currentLevel : "\u2014";
        currentLevelLabel.setText(lvl);
        switch (lvl.toUpperCase()) {
            case "BASSO": currentLevelLabel.setForeground(ModernTheme.GREEN);  break;
            case "MEDIO": currentLevelLabel.setForeground(ModernTheme.YELLOW); break;
            case "ALTO":  currentLevelLabel.setForeground(ModernTheme.RED);    break;
            default:      currentLevelLabel.setForeground(ModernTheme.TEXT_SEC);
        }

        trendLabel.setText((trend != null) ? trend : "\u2014");
        trendLabel.setForeground(ModernTheme.TEXT_SEC);
    }
}