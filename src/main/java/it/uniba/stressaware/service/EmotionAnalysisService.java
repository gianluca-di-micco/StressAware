package it.uniba.stressaware.service;

import it.uniba.stressaware.model.Emotion;
import it.uniba.stressaware.model.EmotionResult;
import it.uniba.stressaware.model.EmotionScore;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class EmotionAnalysisService {

    private static final Map<Emotion, List<String>> dictionary = new HashMap<>();

    static {

        dictionary.put(Emotion.JOY, Arrays.asList(
                "felice", "contento", "contenta", "gioioso", "gioiosa", "entusiasta",
                "soddisfatto", "soddisfatta", "benissimo", "ottimo", "allegro", "allegra",
                "felicità", "meraviglioso", "fantastico", "super", "favoloso", "figo",
                "benone", "alla grande", "stupendo", "eccezionale", "magnifico",
                "euforico", "euforica", "esaltato", "esaltata", "serena", "sereno",
                "bello", "bellissimo", "preferita", "preferito", "vinto", "vinta",
                "felicissimo", "felicissima", "passato", "passata", "massimo", "massima",
                "vincere", "vincitore", "vincitrice", "successo", "trionfo", "orgoglioso",
                "orgogliosa", "sorpreso", "sorpresa", "meraviglia", "mirabile", "splendido",
                "splendida", "perfezione", "perfetto", "perfetta", "ideale", "ottimale"
        ));

        dictionary.put(Emotion.CALM, Arrays.asList(
                "sereno", "serena", "tranquillo", "tranquilla", "rilassato", "rilassata",
                "calmo", "calma", "in pace", "pace", "riposato", "riposata", "sollievo",
                "zen", "equilibrio", "pacifico", "pacifica", "disteso", "distesa",
                "leggero", "leggera", "spensierato", "spensierata", "quieto", "quieta",
                "bene"
        ));

        dictionary.put(Emotion.ANXIETY, Arrays.asList(
                "ansia", "ansioso", "ansiosa", "agitato", "agitata", "preoccupato",
                "preoccupata", "sopraffatto", "sopraffatta", "non ce la faccio", "teso", "tesa",
                "angoscia", "angosciato", "angosciata", "apprensione", "panico",
                "irrequieto", "irrequieta", "inquieto", "inquieta", "agitazione",
                "pensieri", "ruminazione", "loop", "blocco", "nervoso", "nervosa", "nervosismo",
                "tensione", "tremori", "tremore", "palpitazioni", "non so come fare",
                "non so come continuare", "non so come farcela", "non ho studiato niente",
                "troppi compiti", "non ho tempo per niente", "slides non sufficienti",
                "non so come studiare", "stipendio basso", "non basta", "caricato di troppe responsabilità"
        ));

        dictionary.put(Emotion.FEAR, Arrays.asList(
                "panico", "terrorizzato", "terrorizzata", "paura", "spaventato",
                "spaventata", "terrore", "temo", "timore", "fobia", "spavento",
                "orrore", "orrendo", "spaventoso", "spaventosa",
                "terrorizza", "terrorizzante"
        ));

        dictionary.put(Emotion.ANGER, Arrays.asList(
                "arrabbiato", "arrabbiata", "furioso", "furiosa", "incazzato", "incazzata",
                "odio", "frustrato", "frustrata", "infastidito", "infastidita", "rabbia",
                "irritato", "irritata", "esasperato", "esasperata", "seccato", "seccata",
                "infuriato", "infuriata", "collera", "ira", "astio", "risentimento",
                "litigio", "litigato", "litiga", "conflitto", "urla", "urlare", "urlando"
        ));

        dictionary.put(Emotion.SADNESS, Arrays.asList(
                "triste", "depresso", "depressa", "disperato", "disperata", "piango",
                "solo", "sola", "vuoto", "vuota", "malinconia", "tristezza", "deluso", "delusa",
                "amarezza", "piangere",
                "male", "malissimo", "abbattuto", "abbattuta", "giù", "cupo", "cupa",
                "sconfortato", "sconfortata", "avvilito", "avvilita", "tristo", "sfiduciato",
                "scoraggiato", "scoraggiata", "demoralizzato", "demoralizzata",
                "sconsolato", "sconsolata", "pianto", "pianti", "lacrime",
                "terribile", "brutto", "brutta", "orribile", "impossibile", "sfiga",
                "sventura", "disastro", "catastrofe", "mi sento solo", "abbandonato",
                "abbandonata", "mi sento abbandonato", "mi sento abbandonata",
                "non mi sento bene", "non mi capisce", "non mi capiscono"
        ));

        dictionary.put(Emotion.FATIGUE, Arrays.asList(
                "stanco", "stanca", "esausto", "esausta", "sfinito", "sfinita",
                "stremato", "stremata", "senza energie", "esaurito", "esaurita", "sonno",
                "affaticato", "affaticata", "stanchezza", "esaurimento",
                "spossato", "spossata", "a pezzi", "distrutto", "distrutta",
                "non dormo", "insonnia", "sveglio tutta la notte", "crollo",
                "non ho forze", "senza forze", "pesante", "non ho più energia"
        ));

        dictionary.put(Emotion.STRESS, Arrays.asList(
                "stress", "stressato", "stressata", "pressione", "troppo lavoro",
                "carico", "sovraccarico", "burnout", "scadenze", "scadenza",
                "tensione", "stressante", "stressoso", "stressosa",
                "casino", "caos", "brutto periodo", "tutto storto", "non ce la faccio",
                "oberato", "oberata", "sommerso", "sommersa", "travolto", "travolta",
                "in ritardo", "sotto pressione", "mille cose", "troppe cose", "troppi impegni",
                "bloccato", "bloccata", "impazzire", "impazzisco", "sto per impazzire",
                "infinite", "tutta la giornata", "progetto bloccato", "riunioni infinite"
        ));


    }
    /**
     * Controlla se una parola o frase è presente come parola intera nel testo.
     */
    private static boolean containsWholeWord(String text, String phrase) {
        // Pattern per cercare frase come parole intere (anche con apostrofo)
        String regex;
        if (phrase.contains(" ")) {
            // Frase multi‑parola: cerca la sequenza esatta, circondata da limiti di parola
            String[] words = phrase.split(" ");
            StringBuilder patternBuilder = new StringBuilder();
            patternBuilder.append("\\b");
            for (int i = 0; i < words.length; i++) {
                if (i > 0) patternBuilder.append("\\s+");
                patternBuilder.append(Pattern.quote(words[i]));
            }
            patternBuilder.append("\\b");
            regex = patternBuilder.toString();
        } else {
            // Parola singola
            regex = "\\b" + Pattern.quote(phrase) + "\\b";
        }
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex, java.util.regex.Pattern.CASE_INSENSITIVE);
        return pattern.matcher(text).find();
    }

    private static boolean isWordNegated(String text, String phrase) {
        // Cerca la parola/frase intera, e controlla se c'è una negazione entro 20 caratteri prima
        // ma senza segni di punteggiatura che separino le proposizioni
        String regex;
        if (phrase.contains(" ")) {
            String[] words = phrase.split(" ");
            StringBuilder patternBuilder = new StringBuilder();
            patternBuilder.append("\\b");
            for (int i = 0; i < words.length; i++) {
                if (i > 0) patternBuilder.append("\\s+");
                patternBuilder.append(Pattern.quote(words[i]));
            }
            patternBuilder.append("\\b");
            regex = patternBuilder.toString();
        } else {
            regex = "\\b" + Pattern.quote(phrase) + "\\b";
        }
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex, java.util.regex.Pattern.CASE_INSENSITIVE);
        java.util.regex.Matcher matcher = pattern.matcher(text);
        
        while (matcher.find()) {
            String context = text.substring(Math.max(0, matcher.start() - 40), matcher.start()).trim().toLowerCase();
            // Se nel context ci sono segni di punteggiatura (virgola, punto, ecc.), non considerare la negazione
            if (context.contains(",") || context.contains(".") || context.contains("!") || context.contains("?")) {
                continue;
            }
            String[] negations = {"non", "mai", "senza", "neanche", "nessun", "nessuno", "nessuna", "mica"};
            for (String neg : negations) {
                if (context.endsWith(neg) || context.contains(neg + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Map<Emotion, Integer> countEmotions(String text) {
        Map<Emotion, Integer> scores = new HashMap<>();
        Set<String> processedPhrases = new HashSet<>();
        
        // Ordiniamo frasi per lunghezza decrescente per gestire prima le frasi più lunghe
        List<String> allPhrases = new ArrayList<>();
        for (Emotion emotion : dictionary.keySet()) {
            allPhrases.addAll(dictionary.get(emotion));
        }
        allPhrases.sort((a, b) -> Integer.compare(b.length(), a.length()));
        
        for (String phrase : allPhrases) {
            String lowerPhrase = phrase.toLowerCase();
            if (processedPhrases.contains(lowerPhrase)) {
                continue;
            }
            if (containsWholeWord(text, phrase)) {
                // Contiamo la frase per TUTTE le emozioni che la contengono
                for (Map.Entry<Emotion, List<String>> entry : dictionary.entrySet()) {
                    Emotion emotion = entry.getKey();
                    if (entry.getValue().stream().anyMatch(p -> p.equalsIgnoreCase(phrase))) {
                        boolean negated = isWordNegated(text, phrase);
                        Emotion targetEmotion = emotion;
                        if (negated) {
                            if (emotion == Emotion.JOY) {
                                targetEmotion = Emotion.SADNESS;
                            } else if (emotion == Emotion.CALM) {
                                targetEmotion = Emotion.ANXIETY;
                            } else if (emotion != Emotion.NEUTRAL) {
                                targetEmotion = Emotion.CALM;
                            }
                        }
                        scores.put(targetEmotion, scores.getOrDefault(targetEmotion, 0) + 1);
                    }
                }
                processedPhrases.add(lowerPhrase); // Non processiamo di nuovo questa frase
                
                // Se è una frase negativa, aggiungi anche la sua versione positiva a processedPhrases per evitare che venga contata
                if (lowerPhrase.startsWith("non ")) {
                    String positivePhrase = lowerPhrase.substring(4); // Rimuovi "non "
                    processedPhrases.add(positivePhrase);
                }
            }
        }
        return scores;
    }

    /**
     * Analizza il testo e restituisce tutte le informazioni sulle emozioni.
     */
    public static EmotionResult analyze(String text) {

        text = text.toLowerCase();

        Map<Emotion, Integer> scores = countEmotions(text);
        List<Emotion> detectedEmotions = new ArrayList<>();

        for (Map.Entry<Emotion, Integer> entry : scores.entrySet()) {
            if (entry.getValue() > 0) {
                detectedEmotions.add(entry.getKey());
            }
        }

        if (detectedEmotions.isEmpty()) {
            detectedEmotions.add(Emotion.NEUTRAL);
            scores.put(Emotion.NEUTRAL, 1);
        }

        // Ordina le emozioni rilevate per punteggio decrescente per determinare la principale
        detectedEmotions.sort((e1, e2) -> Integer.compare(scores.getOrDefault(e2, 0), scores.getOrDefault(e1, 0)));
        Emotion mainEmotion = detectedEmotions.get(0);

        EmotionResult result = new EmotionResult();
        result.setMainEmotion(mainEmotion);
        result.setDetectedEmotions(detectedEmotions);
        result.setScores(scores);

        List<EmotionScore> emotionScores = calculateEmotionScores(text);
        result.setEmotionScores(emotionScores);
        return result;

    }

    /**
     * Restituisce le emozioni ordinate per punteggio.
     */
    private static List<EmotionScore> calculateEmotionScores(String text) {

        text = text.toLowerCase();

        Map<Emotion, Integer> rawScores = countEmotions(text);
        Map<Emotion, EmotionScore> scores = new HashMap<>();

        for (Map.Entry<Emotion, Integer> entry : rawScores.entrySet()) {
            if (entry.getValue() > 0) {
                scores.put(entry.getKey(), new EmotionScore(entry.getKey(), entry.getValue()));
            }
        }

        if (scores.isEmpty()) {
            scores.put(
                    Emotion.NEUTRAL,
                    new EmotionScore(Emotion.NEUTRAL, 1)
            );
        }

        int totalOccurrences = scores.values()
                .stream()
                .mapToInt(EmotionScore::getOccurrences)
                .sum();

        for (EmotionScore emotionScore : scores.values()) {

            double percentage =
                    totalOccurrences == 0
                            ? 0
                            : (emotionScore.getOccurrences() * 100.0)
                            / totalOccurrences;

            emotionScore.setPercentage(
                    Math.round(percentage * 10.0) / 10.0
            );
        }

        return scores.values()
                .stream()
                .sorted((a, b) ->
                        Integer.compare(
                                b.getOccurrences(),
                                a.getOccurrences()))
                .collect(Collectors.toList());

    }
}
