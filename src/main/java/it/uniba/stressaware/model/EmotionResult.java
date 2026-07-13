package it.uniba.stressaware.model;

import java.util.List;
import java.util.Map;

public class EmotionResult {

    private Emotion mainEmotion;

    private List<Emotion> detectedEmotions;

    // Vecchio formato (lo teniamo per compatibilità)
    private Map<Emotion, Integer> scores;

    // Nuovo formato
    private List<EmotionScore> emotionScores;

    public Emotion getMainEmotion() {
        return mainEmotion;
    }

    public void setMainEmotion(Emotion mainEmotion) {
        this.mainEmotion = mainEmotion;
    }

    public List<Emotion> getDetectedEmotions() {
        return detectedEmotions;
    }

    public void setDetectedEmotions(List<Emotion> detectedEmotions) {
        this.detectedEmotions = detectedEmotions;
    }

    public Map<Emotion, Integer> getScores() {
        return scores;
    }

    public void setScores(Map<Emotion, Integer> scores) {
        this.scores = scores;
    }

    public List<EmotionScore> getEmotionScores() {
        return emotionScores;
    }

    public void setEmotionScores(List<EmotionScore> emotionScores) {
        this.emotionScores = emotionScores;
    }

}