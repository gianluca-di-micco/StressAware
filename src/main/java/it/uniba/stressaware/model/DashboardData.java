package it.uniba.stressaware.model;

import java.util.List;

public class DashboardData {

    private int currentScore;

    private String currentLevel;

    private String currentCategory;

    private String advice;

    private String trend;

    private double averageStress;

    private int analysisCount;

    private List<Integer> history;

    private String lastMessage;

    private String lastUpdateTime;
    private List<String> linguisticIndicators;
    private String originalText;

    public int getCurrentScore() {
        return currentScore;
    }

    public void setCurrentScore(int currentScore) {
        this.currentScore = currentScore;
    }

    public String getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(String currentLevel) {
        this.currentLevel = currentLevel;
    }

    public String getCurrentCategory() {
        return currentCategory;
    }

    public void setCurrentCategory(String currentCategory) {
        this.currentCategory = currentCategory;
    }

    public String getAdvice() {
        return advice;
    }

    public void setAdvice(String advice) {
        this.advice = advice;
    }

    public String getTrend() {
        return trend;
    }

    public void setTrend(String trend) {
        this.trend = trend;
    }

    public double getAverageStress() {
        return averageStress;
    }

    public void setAverageStress(double averageStress) {
        this.averageStress = averageStress;
    }

    public int getAnalysisCount() {
        return analysisCount;
    }

    public void setAnalysisCount(int analysisCount) {
        this.analysisCount = analysisCount;
    }

    public List<Integer> getHistory() {
        return history;
    }

    public void setHistory(List<Integer> history) {
        this.history = history;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getLastUpdateTime() {
        return lastUpdateTime;
    }

    public void setLastUpdateTime(String lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }

    public List<String> getLinguisticIndicators() {
        return linguisticIndicators;
    }

    public void setLinguisticIndicators(List<String> linguisticIndicators) {
        this.linguisticIndicators = linguisticIndicators;
    }

    public String getOriginalText() {
        return originalText;
    }

    public void setOriginalText(String originalText) {
        this.originalText = originalText;
    }
}