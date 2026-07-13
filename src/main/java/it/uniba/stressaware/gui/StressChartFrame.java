package it.uniba.stressaware.gui;

import it.uniba.stressaware.service.CsvManager;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StressChartFrame extends JFrame {

    private static StressChartFrame instance;

    private StressChart chart;
    private DashboardPanel dashboardPanel;
    private HistoryListPanel historyPanel;

    private StressChartFrame() {

        super("StressAware \u2014 Dashboard");

        getContentPane().setBackground(ModernTheme.BG_DARK);
        setLayout(new BorderLayout(0, 0));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ModernTheme.BG_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ModernTheme.BORDER),
                BorderFactory.createEmptyBorder(16, 24, 16, 24)
        ));

        JLabel title = new JLabel("\uD83D\uDCC8  Andamento Stress");
        title.setFont(ModernTheme.font(Font.BOLD, 22));
        title.setForeground(ModernTheme.TEXT_PRI);

        JLabel subtitle = new JLabel("Grafico storico e analisi recenti");
        subtitle.setFont(ModernTheme.font(Font.PLAIN, 13));
        subtitle.setForeground(ModernTheme.TEXT_SEC);

        header.add(title,    BorderLayout.WEST);
        header.add(subtitle, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Data
        List<Integer> scores = CsvManager.loadScores();
        int currentScore     = CsvManager.getLastScore();
        String currentLevel  = CsvManager.getLastLevel();
        String trend         = CsvManager.getLastTrend();

        // Left panel: chart container + KPI bar
        chart = new StressChart(scores);
        JScrollPane chartScroll = new JScrollPane(chart);
        chartScroll.setBorder(null);
        chartScroll.getViewport().setBackground(ModernTheme.BG_DARK);
        chartScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        chartScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        dashboardPanel = new DashboardPanel();
        dashboardPanel.updateData(scores, currentScore, currentLevel, trend);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(ModernTheme.BG_DARK);
        leftPanel.add(chartScroll,    BorderLayout.CENTER);
        leftPanel.add(dashboardPanel, BorderLayout.SOUTH);

        // Right panel: history list
        historyPanel = new HistoryListPanel();

        // Split pane
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, historyPanel);
        split.setDividerSize(4);
        split.setDividerLocation(600);
        split.setResizeWeight(0.65);
        split.setBorder(null);
        split.setBackground(ModernTheme.BG_DARK);
        add(split, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
    }

    public static void showDashboard() {
        SwingUtilities.invokeLater(() -> {
            if (instance == null || !instance.isDisplayable()) {
                instance = new StressChartFrame();
                instance.setVisible(true);
            } else {
                instance.updateDashboard();
                instance.toFront();
            }
        });
    }

    private void updateDashboard() {

        List<Integer> scores = CsvManager.loadScores();
        int currentScore     = CsvManager.getLastScore();
        String currentLevel  = CsvManager.getLastLevel();
        String trend         = CsvManager.getLastTrend();

        JSplitPane split = (JSplitPane) getContentPane().getComponent(1);
        JPanel leftPanel = (JPanel) split.getLeftComponent();

        // Replace chart scroll pane
        Component center = ((BorderLayout) leftPanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (center != null) leftPanel.remove(center);

        chart = new StressChart(scores);
        JScrollPane chartScroll = new JScrollPane(chart);
        chartScroll.setBorder(null);
        chartScroll.getViewport().setBackground(ModernTheme.BG_DARK);
        chartScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        chartScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        leftPanel.add(chartScroll, BorderLayout.CENTER);

        dashboardPanel.updateData(scores, currentScore, currentLevel, trend);
        historyPanel.loadHistory();

        revalidate();
        repaint();
    }
}