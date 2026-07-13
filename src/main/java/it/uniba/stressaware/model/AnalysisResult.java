package it.uniba.stressaware.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AnalysisResult {

    private final String originalText;
    private final int stressScore;
    private final StressLevel stressLevel;
    private final StressCategory stressCategory;
    private final LocalDateTime timestamp;
    private EmotionResult emotionResult;

    private final List<String> linguisticIndicators;
    private final List<String> paralinguisticIndicators;

    private String recommendation;

    public AnalysisResult(String originalText,
                          int stressScore,
                          StressLevel stressLevel,
                          StressCategory stressCategory,
                          LocalDateTime timestamp,
                          List<String> linguisticIndicators,
                          List<String> paralinguisticIndicators,
                          String recommendation) {

        this.originalText = originalText;
        this.stressScore = stressScore;
        this.stressLevel = stressLevel;
        this.stressCategory = stressCategory;
        this.timestamp = timestamp;

        this.linguisticIndicators = new ArrayList<>(linguisticIndicators);
        this.paralinguisticIndicators = new ArrayList<>(paralinguisticIndicators);

        this.recommendation = recommendation;
    }

    public AnalysisResult(String originalText,
                          int stressScore,
                          StressLevel stressLevel) {

        this.originalText = originalText;
        this.stressScore = stressScore;
        this.stressLevel = stressLevel;

        this.stressCategory = StressCategory.GENERIC;

        this.timestamp = LocalDateTime.now();

        this.linguisticIndicators = new ArrayList<>();
        this.paralinguisticIndicators = new ArrayList<>();

        this.recommendation = "";
    }

    public String getOriginalText() {
        return originalText;
    }

    public int getStressScore() {
        return stressScore;
    }

    public StressLevel getStressLevel() {
        return stressLevel;
    }

    public StressCategory getStressCategory() {
        return stressCategory;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public List<String> getLinguisticIndicators() {
        return linguisticIndicators;
    }

    public List<String> getParalinguisticIndicators() {
        return paralinguisticIndicators;
    }

    public void addLinguisticIndicator(String indicator) {
        linguisticIndicators.add(indicator);
    }

    public void addParalinguisticIndicator(String indicator) {
        paralinguisticIndicators.add(indicator);
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public EmotionResult getEmotionResult() {
        return emotionResult;
    }

    public void setEmotionResult(EmotionResult emotionResult) {
        this.emotionResult = emotionResult;
    }

}