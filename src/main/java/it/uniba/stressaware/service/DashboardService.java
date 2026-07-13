package it.uniba.stressaware.service;

import it.uniba.stressaware.model.DashboardData;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DashboardService {

    private static final DashboardData data = new DashboardData();

    public static synchronized void update(int score,
                                           String level,
                                           String category,
                                           String originalText,
                                           List<String> linguisticIndicators,
                                           String advice) {

        data.setCurrentScore(score);
        data.setCurrentLevel(level);
        data.setCurrentCategory(category);
        data.setOriginalText(originalText);
        data.setLinguisticIndicators(linguisticIndicators);
        data.setAdvice(advice);

        data.setLastUpdateTime(LocalDateTime.now().toString());

        if (data.getHistory() == null) {
            data.setHistory(new ArrayList<>());
        }

        data.getHistory().add(score);
        data.setAnalysisCount(data.getAnalysisCount() + 1);

        // media semplice
        double avg = data.getHistory()
                .stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);

        data.setAverageStress(avg);
    }

    public static DashboardData getDashboard() {
        return data;
    }
}