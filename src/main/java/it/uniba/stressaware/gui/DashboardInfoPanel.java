package it.uniba.stressaware.gui;

import it.uniba.stressaware.model.DashboardData;

import javax.swing.*;
import java.awt.*;

public class DashboardInfoPanel extends JPanel {

    private JLabel level;
    private JLabel score;
    private JLabel category;
    private JLabel average;
    private JLabel analyses;
    private JLabel trend;
    private JLabel update;

    public DashboardInfoPanel() {

        setBackground(ModernTheme.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, ModernTheme.BORDER),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(350, 0)); // Aumentata la larghezza da 250 a 350

        JLabel header = new JLabel("Informazioni");
        header.setFont(ModernTheme.font(Font.BOLD, 16));
        header.setForeground(ModernTheme.ACCENT);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(header);
        add(Box.createVerticalStrut(16));

        level    = addRow("\uD83C\uDF21  Livello");
        score    = addRow("\uD83C\uDFAF  Score");
        category = addRow("\uD83D\uDCC2  Categoria");
        average  = addRow("\uD83D\uDCC8  Media");
        analyses = addRow("\uD83D\uDD22  Analisi");
        trend    = addRow("\uD83D\uDCC9  Trend");
        update   = addRow("\uD83D\uDD50  Aggiornamento");
    }

    private JLabel addRow(String keyText) {

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(ModernTheme.BG_CARD);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40)); // Aumentata l'altezza massima
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel key = new JLabel(keyText);
        key.setFont(ModernTheme.font(Font.PLAIN, 12));
        key.setForeground(ModernTheme.TEXT_SEC);

        JLabel val = new JLabel("\u2014");
        val.setFont(ModernTheme.font(Font.BOLD, 13));
        val.setForeground(ModernTheme.TEXT_PRI);
        val.setHorizontalAlignment(SwingConstants.LEFT); // Cambiato da RIGHT a LEFT per vedere più testo
        val.setPreferredSize(new Dimension(230, 30)); // Aggiunta dimensione preferita per il valore

        row.add(key, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER); // Cambiato da EAST a CENTER per più spazio
        add(row);

        add(Box.createVerticalStrut(6));

        JSeparator sep = new JSeparator();
        sep.setForeground(ModernTheme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        add(sep);

        add(Box.createVerticalStrut(6));

        return val;
    }

    public void refresh(DashboardData data) {

        level.setText(data.getCurrentLevel());
        score.setText(String.valueOf(data.getCurrentScore()));
        category.setText(data.getCurrentCategory());
        average.setText(String.format("%.2f", data.getAverageStress()));
        analyses.setText(String.valueOf(data.getAnalysisCount()));
        trend.setText(data.getTrend());
        update.setText(data.getLastUpdateTime());

        // Color coding
        String lvl = (data.getCurrentLevel() != null)
                ? data.getCurrentLevel().toUpperCase() : "";
        switch (lvl) {
            case "BASSO":   level.setForeground(ModernTheme.GREEN);    break;
            case "MEDIO":   level.setForeground(ModernTheme.YELLOW);   break;
            case "ALTO":    level.setForeground(ModernTheme.RED);      break;
            case "INCERTO": level.setForeground(ModernTheme.TEXT_SEC); break;
            default:        level.setForeground(ModernTheme.TEXT_PRI);
        }

        score.setForeground(ModernTheme.stressColor(data.getCurrentScore()));
        average.setForeground(
                ModernTheme.stressColor((int) Math.round(data.getAverageStress()))
        );
    }
}