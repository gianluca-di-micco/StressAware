package it.uniba.stressaware;

import junit.framework.TestCase;
import it.uniba.stressaware.service.StressAnalyzer;
import it.uniba.stressaware.service.CsvManager;
import it.uniba.stressaware.model.AnalysisResult;
import it.uniba.stressaware.model.StressLevel;
import it.uniba.stressaware.model.StressCategory;

import java.util.ArrayList;
import java.util.List;

public class StressAnalyzerTest extends TestCase {

    public void testEmotionWeightingAndCap() {
        // An input containing multiple negative emotions, which should result in high stress, capped at 10.
        String text = "Sono esausto, stanchissimo e ho un'ansia tremenda per l'esame. Non ce la faccio più.";
        AnalysisResult result = StressAnalyzer.analyze(text);
        
        // Assert score is capped at 10
        assertEquals(10, result.getStressScore());
        assertEquals(StressLevel.ALTO, result.getStressLevel());
    }

    public void testCalmEmotions() {
        // An input containing positive/calm emotions which should yield low stress score (0).
        String text = "Mi sento sereno, rilassato e in pace.";
        AnalysisResult result = StressAnalyzer.analyze(text);
        
        assertEquals(0, result.getStressScore());
        assertEquals(StressLevel.BASSO, result.getStressLevel());
    }

    public void testBurnoutDetection() {
        List<Integer> history = new ArrayList<>();
        // 7 consecutive very high stress scores
        history.add(8);
        history.add(9);
        history.add(8);
        history.add(9);
        history.add(8);
        history.add(9);
        history.add(10);

        List<String> behaviors = CsvManager.detectBehaviorPatterns(history);
        assertTrue(behaviors.contains("BURNOUT"));
    }

    public void testChronicStressDetection() {
        List<Integer> history = new ArrayList<>();
        // 7 consecutive medium-high stress scores (>= 4), but average >= 5.0 and no recovery (< 4)
        history.add(5);
        history.add(6);
        history.add(5);
        history.add(6);
        history.add(5);
        history.add(6);
        history.add(5);

        List<String> behaviors = CsvManager.detectBehaviorPatterns(history);
        assertTrue(behaviors.contains("STRESS_CRONICO"));
        assertFalse(behaviors.contains("BURNOUT"));
    }

    // ===== NUOVI TEST =====

    /**
     * "sto male" deve essere riconosciuto come negativo, NON come POSITIVO.
     */
    public void testStoMaleNotPositive() {
        AnalysisResult result = StressAnalyzer.analyze("sto male");
        assertTrue("'sto male' deve avere score > 0, ma era: " + result.getStressScore(),
                result.getStressScore() > 0);
        assertFalse("'sto male' non deve essere POSITIVE",
                result.getStressCategory() == StressCategory.POSITIVE);
    }

    /**
     * Testo completamente incomprensibile deve dare UNCERTAIN, non POSITIVE.
     */
    public void testIncomprehensibleTextIsUncertain() {
        AnalysisResult result = StressAnalyzer.analyze("asdjfkladsf jklsadf");
        assertEquals("Testo casuale deve essere UNCERTAIN",
                StressCategory.UNCERTAIN, result.getStressCategory());
    }

    /**
     * Una giornata pesante con litigio col capo deve dare score medio-alto.
     */
    public void testGiornataPesanteConLitigio() {
        AnalysisResult result = StressAnalyzer.analyze(
                "Oggi è stata una giornata pesante, ho litigato col mio capo");
        assertTrue("Giornata pesante con litigio deve avere score >= 3, ma era: "
                        + result.getStressScore(),
                result.getStressScore() >= 3);
    }

    /**
     * "Ho avuto una brutta giornata" deve dare score > 0.
     */
    public void testBruttaGiornata() {
        AnalysisResult result = StressAnalyzer.analyze("Ho avuto una brutta giornata");
        assertTrue("'brutta giornata' deve avere score > 0, ma era: "
                        + result.getStressScore(),
                result.getStressScore() > 0);
    }

    /**
     * Testo positivo esplicito deve essere POSITIVE.
     */
    public void testPositiveExplicit() {
        AnalysisResult result = StressAnalyzer.analyze(
                "Oggi è stata una bella giornata, mi sento bene");
        assertEquals(StressCategory.POSITIVE, result.getStressCategory());
        assertEquals(0, result.getStressScore());
    }

    /**
     * Racconto di una giornata stressante con dettagli deve dare score alto.
     */
    public void testNarrativeStressfulDay() {
        AnalysisResult result = StressAnalyzer.analyze(
                "Mi sono svegliato con il mal di testa, poi ho avuto una discussione "
                + "con un collega e sono stanco morto. Non ce la faccio più.");
        assertTrue("Racconto negativo deve avere score >= 5, ma era: "
                        + result.getStressScore(),
                result.getStressScore() >= 5);
    }

    /**
     * "mi sento male" deve essere riconosciuto come negativo.
     */
    public void testMiSentoMale() {
        AnalysisResult result = StressAnalyzer.analyze("mi sento male");
        assertTrue("'mi sento male' deve avere score > 0, ma era: "
                        + result.getStressScore(),
                result.getStressScore() > 0);
    }

    // ===== TEST PER FRASI POSITIVE =====
    public void testGiornataPreferita() {
        AnalysisResult result = StressAnalyzer.analyze("Oggi è la mia giornata preferita!");
        assertTrue("'giornata preferita' deve avere segnali positivi",
                result.getStressCategory() == StressCategory.POSITIVE || result.getStressScore() == 0);
    }

    public void testVintoConcorso() {
        AnalysisResult result = StressAnalyzer.analyze("Ho vinto al concorso, sono felicissimo!");
        assertEquals("'vinto al concorso' deve essere POSITIVE",
                StressCategory.POSITIVE, result.getStressCategory());
    }

    public void testPassatoEsame() {
        AnalysisResult result = StressAnalyzer.analyze("Ho passato l'esame con il massimo dei voti!");
        assertEquals("'passato l'esame con massimo voti' deve essere POSITIVE",
                StressCategory.POSITIVE, result.getStressCategory());
    }

    // ===== TEST PER FRASI NEGATIVE TIPICHE =====
    public void testConflittoCollega() {
        AnalysisResult result = StressAnalyzer.analyze("Ho avuto un piccolo conflitto con un collega, mi ha infastidito.");
        assertTrue("Conflitto con collega deve avere score > 0", result.getStressScore() > 0);
    }

    public void testStudioEsausto() {
        AnalysisResult result = StressAnalyzer.analyze("Oggi studio da 6 ore, sono terribilmente stanco!");
        assertTrue("Studio esausto deve avere score > 3", result.getStressScore() >= 3);
    }

    public void testNonMiCapiscono() {
        AnalysisResult result = StressAnalyzer.analyze("La mia famiglia non mi capisce, mi sento solo.");
        assertTrue("'non mi capiscono' deve avere score > 0", result.getStressScore() > 0);
    }

    public void testStoPerImpazzire() {
        AnalysisResult result = StressAnalyzer.analyze("Coda infinita in autostrada, sto per impazzire!");
        assertTrue("'sto per impazzire' deve avere score alto", result.getStressScore() >= 3);
    }

    public void testAbbanadonato() {
        AnalysisResult result = StressAnalyzer.analyze("Mi sento abbandonato da tutti, è terribile.");
        assertTrue("'abbandonato' deve avere score alto", result.getStressScore() >= 3);
    }
}
