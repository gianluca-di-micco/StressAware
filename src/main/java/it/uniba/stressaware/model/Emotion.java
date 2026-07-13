package it.uniba.stressaware.model;

public enum Emotion {

    JOY(-3),
    CALM(-3),
    ANXIETY(3),
    FEAR(3),
    ANGER(2),
    SADNESS(2),
    FATIGUE(2),
    STRESS(4),
    NEUTRAL(0);

    private final int weight;

    Emotion(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }

}