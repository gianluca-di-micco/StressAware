package it.uniba.stressaware.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.GeneralPath;
import java.util.List;

public class StressChart extends JPanel {

    private final List<Integer> scores;

    public StressChart(List<Integer> scores) {
        this.scores = scores;
        // Dimensione preferita dinamica in base al numero di dati
        int minWidth = 600;
        int widthPerPoint = 80;
        int preferredWidth = Math.max(minWidth, scores.size() * widthPerPoint);
        setPreferredSize(new Dimension(preferredWidth, 450));
        setBackground(ModernTheme.BG_DARK);
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,   RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width  = getWidth();
        int height = getHeight();

        int mL = 72, mB = 70, mT = 40, mR = 40;
        int gW = width  - mL - mR;
        int gH = height - mT - mB;

        // Sfondo
        g2.setColor(ModernTheme.BG_DARK);
        g2.fillRect(0, 0, width, height);

        int maxScore = 10;

        // Griglia e scala Y
        for (int i = 0; i <= maxScore; i += 2) {
            int y = mT + gH - (i * gH / maxScore);

            g2.setColor(ModernTheme.BORDER);
            g2.setStroke(new BasicStroke(0.8f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND, 0, new float[]{4, 5}, 0));
            g2.drawLine(mL, y, mL + gW, y);
            g2.setStroke(new BasicStroke(1));

            g2.setColor(ModernTheme.TEXT_SEC);
            g2.setFont(ModernTheme.font(Font.PLAIN, 11));
            g2.drawString(String.valueOf(i), mL - 26, y + 4);
        }

        // Assi
        g2.setColor(ModernTheme.BORDER);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(mL, mT, mL, mT + gH);
        g2.drawLine(mL, mT + gH, mL + gW, mT + gH);
        g2.setStroke(new BasicStroke(1));

        if (scores.isEmpty()) {
            g2.setColor(ModernTheme.TEXT_SEC);
            g2.setFont(ModernTheme.font(Font.PLAIN, 14));
            String msg = "Nessun dato disponibile";
            g2.drawString(msg, mL + (gW - g2.getFontMetrics().stringWidth(msg)) / 2, mT + gH / 2);
            return;
        }

        int n = scores.size();
        int stepX = (n > 1) ? gW / (n - 1) : 0;

        int[] xs = new int[n];
        int[] ys = new int[n];

        for (int i = 0; i < n; i++) {
            xs[i] = mL + (n > 1 ? i * stepX : gW / 2);
            ys[i] = mT + gH - scores.get(i) * gH / maxScore;
        }

        // Area sotto la linea (gradiente semitrasparente)
        GeneralPath area = new GeneralPath();
        area.moveTo(xs[0], mT + gH);
        for (int i = 0; i < n; i++) {
            area.lineTo(xs[i], ys[i]);
        }
        area.lineTo(xs[n - 1], mT + gH);
        area.closePath();

        Paint savedPaint = g2.getPaint();
        Color accentAlpha = new Color(ModernTheme.ACCENT.getRed(), ModernTheme.ACCENT.getGreen(), ModernTheme.ACCENT.getBlue(), 45);
        Color bgDarkAlpha = new Color(ModernTheme.BG_DARK.getRed(), ModernTheme.BG_DARK.getGreen(), ModernTheme.BG_DARK.getBlue(), 0);
        g2.setPaint(new GradientPaint(
                0, mT,      accentAlpha,
                0, mT + gH, bgDarkAlpha
        ));
        g2.fill(area);
        g2.setPaint(savedPaint);

        // Linea principale con gradiente per colore
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 1; i < n; i++) {
            Color c1 = ModernTheme.stressColor(scores.get(i - 1));
            Color c2 = ModernTheme.stressColor(scores.get(i));
            g2.setPaint(new GradientPaint(xs[i - 1], ys[i - 1], c1, xs[i], ys[i], c2));
            g2.drawLine(xs[i - 1], ys[i - 1], xs[i], ys[i]);
        }
        g2.setStroke(new BasicStroke(1));

        // Punti, glow, etichette (solo se c'è spazio sufficiente)
        boolean showLabels = n <= 15 || (stepX > 40);
        for (int i = 0; i < n; i++) {
            int s = scores.get(i);
            Color c = ModernTheme.stressColor(s);

            // Glow esterno
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 55));
            g2.fillOval(xs[i] - 11, ys[i] - 11, 22, 22);

            // Cerchio colorato
            g2.setColor(c);
            g2.fillOval(xs[i] - 6, ys[i] - 6, 12, 12);

            // Cerchio interno (dark)
            g2.setColor(ModernTheme.BG_DARK);
            g2.fillOval(xs[i] - 3, ys[i] - 3, 6, 6);

            if (showLabels) {
                // Valore sopra il punto
                g2.setColor(ModernTheme.TEXT_PRI);
                g2.setFont(ModernTheme.font(Font.BOLD, 11));
                g2.drawString(String.valueOf(s), xs[i] - 4, ys[i] - 14);

                // Numero analisi sull'asse X
                g2.setColor(ModernTheme.TEXT_SEC);
                g2.setFont(ModernTheme.font(Font.PLAIN, 10));
                String idx = "#" + (i + 1);
                g2.drawString(idx, xs[i] - g2.getFontMetrics().stringWidth(idx) / 2, mT + gH + 22);
            }
        }

        // Etichetta asse X
        g2.setColor(ModernTheme.TEXT_SEC);
        g2.setFont(ModernTheme.font(Font.PLAIN, 11));
        g2.drawString("Analisi", mL + gW / 2 - 18, mT + gH + 48);
    }
}