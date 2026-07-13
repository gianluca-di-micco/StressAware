package it.uniba.stressaware.model;

public class EmotionScore {

    private Emotion emotion;

    private int occurrences;

    private double percentage;

    public EmotionScore(Emotion emotion, int occurrences) {

        this.emotion = emotion;
        this.occurrences = occurrences;

    }

    public Emotion getEmotion() {
        return emotion;
    }

    public int getOccurrences() {
        return occurrences;
    }

    public void addOccurrence() {
        occurrences++;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

}