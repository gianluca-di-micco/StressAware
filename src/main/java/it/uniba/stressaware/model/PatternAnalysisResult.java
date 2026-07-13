package it.uniba.stressaware.model;

import java.util.ArrayList;
import java.util.List;

public class PatternAnalysisResult {

    private int score;

    private final List<String> indicators =
            new ArrayList<>();

    public int getScore() {
        return score;
    }

    public void addScore(int value) {
        score += value;
    }

    public List<String> getIndicators() {
        return indicators;
    }

    public void addIndicator(String indicator) {
        indicators.add(indicator);
    }

}