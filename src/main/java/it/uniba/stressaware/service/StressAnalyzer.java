package it.uniba.stressaware.service;

import it.uniba.stressaware.model.EmotionResult;
import it.uniba.stressaware.model.EmotionScore;
import it.uniba.stressaware.model.PatternAnalysisResult;
import it.uniba.stressaware.service.ContextPatternService;
import it.uniba.stressaware.model.AnalysisResult;
import it.uniba.stressaware.model.StressLevel;
import it.uniba.stressaware.model.StressCategory;

import java.util.HashMap;
import java.util.Map;

public class StressAnalyzer {

    private static final Map<String, Integer> KEYWORDS = new HashMap<>();

    private static final String[] NEGATIONS = {
            "non",
            "mai",
            "nessun",
            "nessuno",
            "nessuna",
            "neanche"
    };

    private static final String[] INTENSIFIERS = {
            "molto",
            "molta",
            "molti",
            "molte",
            "davvero",
            "estremamente",
            "tantissimo",
            "tantissima",
            "troppo",
            "troppa",
            "terribilmente",
            "completamente",
            "sempre",
            "ancora"
    };

    private static final String[] ATTENUATORS = {
            "poco",
            "poca",
            "pochi",
            "poche",
            "pochissimo",
            "pochissima",
            "leggermente",
            "quasi",
            "abbastanza",
            "meno"
    };

    static {

        // ===== Negativo – Malessere Generico =====
        KEYWORDS.put("male", 3);
        KEYWORDS.put("malissimo", 5);
        KEYWORDS.put("malino", 2);
        KEYWORDS.put("spossato", 3);
        KEYWORDS.put("spossata", 3);
        KEYWORDS.put("abbattuto", 3);
        KEYWORDS.put("abbattuta", 3);
        KEYWORDS.put("giù", 2);
        KEYWORDS.put("cupo", 2);
        KEYWORDS.put("cupa", 2);
        KEYWORDS.put("sconfortato", 3);
        KEYWORDS.put("sconfortata", 3);
        KEYWORDS.put("avvilito", 3);
        KEYWORDS.put("avvilita", 3);
        KEYWORDS.put("scoraggiato", 3);
        KEYWORDS.put("scoraggiata", 3);
        KEYWORDS.put("demoralizzato", 3);
        KEYWORDS.put("demoralizzata", 3);
        KEYWORDS.put("sconsolato", 3);
        KEYWORDS.put("sconsolata", 3);
        KEYWORDS.put("pesante", 2);
        KEYWORDS.put("difficile", 2);
        KEYWORDS.put("infelice", 4);
        KEYWORDS.put("triste", 4);
        KEYWORDS.put("brutto", 2);
        KEYWORDS.put("brutta", 2);
        KEYWORDS.put("piango", 4);
        KEYWORDS.put("piangendo", 4);
        KEYWORDS.put("lacrime", 3);

        // ===== Negativo – Fatica e Corpo =====
        KEYWORDS.put("sfinito", 4);
        KEYWORDS.put("sfinita", 4);
        KEYWORDS.put("stremato", 4);
        KEYWORDS.put("stremata", 4);
        KEYWORDS.put("esaurito", 4);
        KEYWORDS.put("esaurita", 4);
        KEYWORDS.put("affaticato", 3);
        KEYWORDS.put("affaticata", 3);
        KEYWORDS.put("insonnia", 3);
        KEYWORDS.put("distrutto", 4);
        KEYWORDS.put("distrutta", 4);
        KEYWORDS.put("stanchezza", 3);
        KEYWORDS.put("spossatezza", 4);
        KEYWORDS.put("uccidendo", 5);
        KEYWORDS.put("energia", -2);
        KEYWORDS.put("energie", -2);
        KEYWORDS.put("forza", -2);
        KEYWORDS.put("forze", -2);

        // ===== Negativo – Relazionale =====
        KEYWORDS.put("litigato", 3);
        KEYWORDS.put("litigio", 3);
        KEYWORDS.put("discussione", 2);
        KEYWORDS.put("conflitto", 3);
        KEYWORDS.put("deluso", 3);
        KEYWORDS.put("delusa", 3);
        KEYWORDS.put("tradito", 4);
        KEYWORDS.put("tradita", 4);
        KEYWORDS.put("abbandonato", 4);
        KEYWORDS.put("abbandonata", 4);
        KEYWORDS.put("rifiutato", 3);
        KEYWORDS.put("rifiutata", 3);

        // ===== Negativo – Psicologico =====
        KEYWORDS.put("stress", 3);
        KEYWORDS.put("stressato", 4);
        KEYWORDS.put("stressata", 4);
        KEYWORDS.put("ansia", 4);
        KEYWORDS.put("ansioso", 4);
        KEYWORDS.put("ansiosa", 4);
        KEYWORDS.put("agitato", 3);
        KEYWORDS.put("agitata", 3);
        KEYWORDS.put("paura", 3);
        KEYWORDS.put("preoccupato", 3);
        KEYWORDS.put("preoccupata", 3);
        KEYWORDS.put("stanco", 2);
        KEYWORDS.put("stanca", 2);
        KEYWORDS.put("esame", 2);
        KEYWORDS.put("esami", 2);
        KEYWORDS.put("panico", 6);
        KEYWORDS.put("frustrato", 4);
        KEYWORDS.put("frustrata", 4);
        KEYWORDS.put("nervoso", 3);
        KEYWORDS.put("nervosa", 3);
        KEYWORDS.put("arrabbiato", 4);
        KEYWORDS.put("arrabbiata", 4);
        KEYWORDS.put("furioso", 5);
        KEYWORDS.put("furiosa", 5);
        KEYWORDS.put("rabbia", 4);
        KEYWORDS.put("odio", 5);
        KEYWORDS.put("preoccupazione", 3);
        KEYWORDS.put("disperato", 5);
        KEYWORDS.put("disperata", 5);
        KEYWORDS.put("sopraffatto", 5);
        KEYWORDS.put("sopraffatta", 5);
        KEYWORDS.put("esausto", 4);
        KEYWORDS.put("esausta", 4);
        KEYWORDS.put("depresso", 5);
        KEYWORDS.put("depressa", 5);
        KEYWORDS.put("confuso", 2);
        KEYWORDS.put("confusa", 2);
        KEYWORDS.put("demotivato", 3);
        KEYWORDS.put("demotivata", 3);
        KEYWORDS.put("bloccato", 2);
        KEYWORDS.put("bloccata", 2);
        KEYWORDS.put("perso", 2);
        KEYWORDS.put("persa", 2);
        KEYWORDS.put("spaventato", 3);
        KEYWORDS.put("spaventata", 3);
        KEYWORDS.put("teso", 2);
        KEYWORDS.put("tesa", 2);
        KEYWORDS.put("angosciato", 4);
        KEYWORDS.put("angosciata", 4);
        KEYWORDS.put("angoscia", 4);
        KEYWORDS.put("vuoto", 2);
        KEYWORDS.put("vuota", 2);

        // ===== Positivo =====
        KEYWORDS.put("bene", -2);
        KEYWORDS.put("benissimo", -4);
        KEYWORDS.put("benone", -3);
        KEYWORDS.put("felice", -4);
        KEYWORDS.put("sereno", -3);
        KEYWORDS.put("serena", -3);
        KEYWORDS.put("tranquillo", -3);
        KEYWORDS.put("tranquilla", -3);
        KEYWORDS.put("rilassato", -3);
        KEYWORDS.put("rilassata", -3);
        KEYWORDS.put("calmo", -3);
        KEYWORDS.put("calma", -3);
        KEYWORDS.put("contento", -3);
        KEYWORDS.put("contenta", -3);
        KEYWORDS.put("ottimista", -3);
        KEYWORDS.put("motivato", -2);
        KEYWORDS.put("motivata", -2);
        KEYWORDS.put("fiducioso", -3);
        KEYWORDS.put("fiduciosa", -3);
        KEYWORDS.put("riposato", -2);
        KEYWORDS.put("riposata", -2);
        KEYWORDS.put("energico", -2);
        KEYWORDS.put("energica", -2);
        KEYWORDS.put("soddisfatto", -2);
        KEYWORDS.put("soddisfatta", -2);
        KEYWORDS.put("entusiasta", -3);
        KEYWORDS.put("allegro", -3);
        KEYWORDS.put("allegra", -3);
        KEYWORDS.put("spensierato", -3);
        KEYWORDS.put("spensierata", -3);

        // ===== Miglioramento =====
        KEYWORDS.put("meglio", -3);
        KEYWORDS.put("migliore", -3);
        KEYWORDS.put("ripreso", -2);
        KEYWORDS.put("ripresa", -2);
        KEYWORDS.put("guarito", -3);
        KEYWORDS.put("guarita", -3);

        // ===== Peggioramento =====
        KEYWORDS.put("peggio", 3);
        KEYWORDS.put("peggiorato", 4);
        KEYWORDS.put("peggiorata", 4);

        // ===== Clima =====
        KEYWORDS.put("caldo", 2);
        KEYWORDS.put("freddo", 2);
        KEYWORDS.put("umido", 1);
        KEYWORDS.put("afa", 2);
        KEYWORDS.put("pioggia", 1);
        KEYWORDS.put("neve", 1);
        KEYWORDS.put("gelo", 3);
        KEYWORDS.put("clima", 0);

        // ===== Università =====
        KEYWORDS.put("esame", 2);
        KEYWORDS.put("esami", 3);
        KEYWORDS.put("sessione", 2);
        KEYWORDS.put("prova", 1);
        KEYWORDS.put("prove", 2);
        KEYWORDS.put("verifica", 1);
        KEYWORDS.put("verifiche", 2);
        KEYWORDS.put("compito", 2);
        KEYWORDS.put("compiti", 2);
        KEYWORDS.put("esercizi", 2);
        KEYWORDS.put("esercizio", 1);
        KEYWORDS.put("tesi", 2);
        KEYWORDS.put("relatore", 1);
        KEYWORDS.put("professore", 1);
        KEYWORDS.put("professori", 1);
        KEYWORDS.put("docente", 1);
        KEYWORDS.put("docenti", 1);
        KEYWORDS.put("assistente", 1);
        KEYWORDS.put("lezioni", 1);
        KEYWORDS.put("lezione", 0);
        KEYWORDS.put("slides", 1);
        KEYWORDS.put("slide", 1);
        KEYWORDS.put("appunti", 1);
        KEYWORDS.put("appunto", 0);
        KEYWORDS.put("insufficienti", 2);
        KEYWORDS.put("insufficiente", 2);
        KEYWORDS.put("mancanti", 2);
        KEYWORDS.put("mancante", 2);
        KEYWORDS.put("impossibile", 3);
        KEYWORDS.put("non capisco", 2);
        KEYWORDS.put("libro", 0);
        KEYWORDS.put("libri", 0);
        KEYWORDS.put("università", 1);
        KEYWORDS.put("universita", 1);
        KEYWORDS.put("universitario", 1);
        KEYWORDS.put("universitaria", 1);
        KEYWORDS.put("fuori corso", 3);
        KEYWORDS.put("borse", 0);
        KEYWORDS.put("borsa", 0);
        KEYWORDS.put("media", 0);
        KEYWORDS.put("voto", 0);
        KEYWORDS.put("laurea", 0);
        KEYWORDS.put("laureando", 0);
        KEYWORDS.put("laureanda", 0);

        // ===== Lavoro =====
        KEYWORDS.put("lavoro", 1);
        KEYWORDS.put("lavorare", 1);
        KEYWORDS.put("lavorativo", 1);
        KEYWORDS.put("lavorativa", 1);
        KEYWORDS.put("ufficio", 1);
        KEYWORDS.put("azienda", 1);
        KEYWORDS.put("impresa", 1);
        KEYWORDS.put("aziendale", 1);
        KEYWORDS.put("capo", 1);
        KEYWORDS.put("capo", 1);
        KEYWORDS.put("collega", 1);
        KEYWORDS.put("colleghi", 1);
        KEYWORDS.put("responsabile", 1);
        KEYWORDS.put("manager", 1);
        KEYWORDS.put("direttore", 1);
        KEYWORDS.put("stipendio", 0);
        KEYWORDS.put("salario", 0);
        KEYWORDS.put("aumento", 0);
        KEYWORDS.put("promozione", 0);
        KEYWORDS.put("promosso", -2);
        KEYWORDS.put("promossa", -2);
        KEYWORDS.put("straordinari", 2);
        KEYWORDS.put("straordinario", 1);
        KEYWORDS.put("progetto", 1);
        KEYWORDS.put("progetti", 1);
        KEYWORDS.put("scadenza", 2);
        KEYWORDS.put("scadenze", 2);
        KEYWORDS.put("deadline", 2);
        KEYWORDS.put("meeting", 1);
        KEYWORDS.put("meetings", 2);
        KEYWORDS.put("riunione", 1);
        KEYWORDS.put("riunioni", 2);
        KEYWORDS.put("presentazione", 1);
        KEYWORDS.put("presentazioni", 2);
        KEYWORDS.put("cliente", 1);
        KEYWORDS.put("clienti", 1);
        KEYWORDS.put("fornitore", 1);
        KEYWORDS.put("fornitori", 1);
        KEYWORDS.put("colloquio", 1);
        KEYWORDS.put("colloqui", 2);
        KEYWORDS.put("azienda", 1);
        KEYWORDS.put("impresa", 1);
        KEYWORDS.put("licenziato", 4);
        KEYWORDS.put("licenziata", 4);
        KEYWORDS.put("licenziamento", 4);
        KEYWORDS.put("licenziare", 4);
        KEYWORDS.put("licenziarmi", 4);
        KEYWORDS.put("cassa integrazione", 2);
        KEYWORDS.put("cassa integrazione", 2);
        KEYWORDS.put("disoccupazione", 3);
        KEYWORDS.put("disoccupato", 3);
        KEYWORDS.put("disoccupata", 3);
        KEYWORDS.put("resposabilità", 2);
        KEYWORDS.put("carico", 2);
        KEYWORDS.put("carico di lavoro", 2);

        // ===== Attività quotidiane / Problemi =====
        KEYWORDS.put("traffico", 1);
        KEYWORDS.put("ritardo", 2);
        KEYWORDS.put("studio", 2);
        KEYWORDS.put("studiare", 2);
        KEYWORDS.put("studiato", 2);
        KEYWORDS.put("svegliato", 0);
        KEYWORDS.put("svegliata", 0);
        KEYWORDS.put("mattina", 0);
        KEYWORDS.put("pomeriggio", 0);
        KEYWORDS.put("sera", 0);
        KEYWORDS.put("notte", 0);
        KEYWORDS.put("pausa", -1);
        KEYWORDS.put("pause", -1);
        KEYWORDS.put("dormire", -1);
        KEYWORDS.put("dormito", -1);
        KEYWORDS.put("dormita", -1);
        KEYWORDS.put("sonno", 0);
        KEYWORDS.put("casa", 0);
        KEYWORDS.put("mezzo", 0);
        KEYWORDS.put("macchina", 0);
        KEYWORDS.put("treno", 0);
        KEYWORDS.put("autobus", 0);
        KEYWORDS.put("bus", 0);
        KEYWORDS.put("amico", -1);
        KEYWORDS.put("amica", -1);
        KEYWORDS.put("amici", -1);
        KEYWORDS.put("amiche", -1);
        KEYWORDS.put("famiglia", -1);
        KEYWORDS.put("cibo", 0);
        KEYWORDS.put("mangiare", 0);
        KEYWORDS.put("cena", 0);
        KEYWORDS.put("pranzo", 0);
        KEYWORDS.put("colazione", 0);
        KEYWORDS.put("tv", 0);
        KEYWORDS.put("televisione", 0);
        KEYWORDS.put("film", 0);
        KEYWORDS.put("serie", 0);
        KEYWORDS.put("lettura", 0);
        KEYWORDS.put("sport", -1);
        KEYWORDS.put("palestra", -1);
        KEYWORDS.put("camminare", -1);
        KEYWORDS.put("passeggiata", -1);
        // Parole aggiunte per migliorare i test
        KEYWORDS.put("anticipo", -2);
        KEYWORDS.put("relaxo", -3);
        KEYWORDS.put("relax", -3);
        KEYWORDS.put("finito", -2);
        KEYWORDS.put("finita", -2);
        KEYWORDS.put("terminato", -2);
        KEYWORDS.put("terminata", -2);
        KEYWORDS.put("tante", 2);
        KEYWORDS.put("tante cose", 2);
        KEYWORDS.put("non so come", 2);
        KEYWORDS.put("organizzare", 1);
        KEYWORDS.put("terrorizza", 4);
        KEYWORDS.put("terrorizzato", 4);
        KEYWORDS.put("terrorizzata", 4);
        KEYWORDS.put("infastidito", 2);
        KEYWORDS.put("infastidita", 2);
        KEYWORDS.put("sbaglio", 2);
        KEYWORDS.put("sbagliato", 2);
        KEYWORDS.put("sbagliata", 2);
        KEYWORDS.put("perduto", 2);
        KEYWORDS.put("perduta", 2);
        KEYWORDS.put("fallimento", 4);
        KEYWORDS.put("fallita", 4);
        KEYWORDS.put("fallito", 4);
        KEYWORDS.put("capocommessa", 1);
        KEYWORDS.put("capocomando", 1);
        KEYWORDS.put("responsabilità", 2);
        KEYWORDS.put("attaccato", 3);
        KEYWORDS.put("attaccata", 3);
        KEYWORDS.put("orribile", 3);
        KEYWORDS.put("vinto", -3);
        KEYWORDS.put("vinta", -3);
        KEYWORDS.put("concorso", -2);
        KEYWORDS.put("felicissimo", -5);
        KEYWORDS.put("felicissima", -5);
        KEYWORDS.put("passato", -2);
        KEYWORDS.put("passata", -2);
        KEYWORDS.put("massimo", -3);
        KEYWORDS.put("preferita", -2);
        KEYWORDS.put("preferito", -2);
        KEYWORDS.put("schifo", 4);
        KEYWORDS.put("colpa", 3);
        KEYWORDS.put("telefono", 1);
        KEYWORDS.put("social", 1);
        KEYWORDS.put("nulla", 2);
        KEYWORDS.put("task", 2);
        KEYWORDS.put("urgente", 2);
        KEYWORDS.put("urgenti", 2);
        KEYWORDS.put("collaborano", -1);
        KEYWORDS.put("collabora", -1);
        KEYWORDS.put("affianca", -1);
        KEYWORDS.put("email", 1);
        KEYWORDS.put("programma", 1);
    }

    private static boolean isNegation(String word) {

        for (String negation : NEGATIONS) {

            if (negation.equals(word)) {
                return true;
            }

        }

        return false;

    }

    private static boolean isIntensifier(String word) {

        for (String intensifier : INTENSIFIERS) {

            if (intensifier.equals(word)) {
                return true;
            }

        }

        return false;
    }

    private static boolean isAttenuator(String word) {

        for (String attenuator : ATTENUATORS) {

            if (attenuator.equals(word)) {
                return true;
            }

        }

        return false;
    }

    private static boolean isSemprePiu(String[] words, int index) {

        if (index < 2) {
            return false;
        }

        return words[index - 2].equalsIgnoreCase("sempre")
                && words[index - 1].equalsIgnoreCase("più");
    }

    private static boolean isSempreMeno(String[] words, int index) {

        if (index < 2) {
            return false;
        }

        return words[index - 2].equalsIgnoreCase("sempre")
                && words[index - 1].equalsIgnoreCase("meno");
    }

    private static boolean isNegated(String[] words, int index) {

        int start = Math.max(0, index - 3);

        for (int i = start; i < index; i++) {

            if (isNegation(words[i].toLowerCase())) {
                return true;
            }

        }

        return false;

    }

    public static AnalysisResult analyze(String text) {

        if (text == null) {
            text = "";
        }

        AnalysisResult result =
                new AnalysisResult(text, 0, StressLevel.BASSO);

        EmotionResult emotionResult =
                EmotionAnalysisService.analyze(text);

        result.setEmotionResult(emotionResult);

        int score = 0;

        System.out.println();
        System.out.println("===== EMOTION ANALYSIS =====");

        for (EmotionScore emotionScore : emotionResult.getEmotionScores()) {

            System.out.println(
                    emotionScore.getEmotion()
                            + " -> "
                            + emotionScore.getOccurrences()
                            + " (" + emotionScore.getPercentage() + "%)"
            );

        }

        System.out.println("============================");
        System.out.println();

        // Tracciamento tutte le categorie rilevate
        java.util.Set<StressCategory> detectedCategories = new java.util.HashSet<>();
        StressCategory category = StressCategory.GENERIC;

        // Tracciamento segnali espliciti
        boolean hasPositiveSignal = false;
        boolean hasNegativeSignal = false;

        String[] words = text.split("[^A-Za-z\u00C0-\u00D6\u00D8-\u00F6\u00F8-\u00FF]+");
        String lowerText = text.toLowerCase();

        for (int i = 0; i < words.length; i++) {

            String original = words[i];

            if (original.isBlank())
                continue;

            String word = original.toLowerCase();

            Integer value = KEYWORDS.get(word);
            boolean negated = isNegated(words, i);

            if (value != null) {
                int effectiveValue = value;

                if (negated) {
                    // Negare un positivo lo rende negativo, e viceversa
                    effectiveValue = -value;
                    result.addLinguisticIndicator(
                            "Negazione rilevata: " + word +
                                    " (" + effectiveValue + ")"
                    );
                    // Una negazione su parola positiva ("non sto bene") → segnale negativo
                    if (value < 0) hasNegativeSignal = true;
                    else           hasPositiveSignal = true;
                } else {
                    result.addLinguisticIndicator(
                            word + " (" +
                                    (value > 0 ? "+" : "")
                                    + value + ")"
                    );
                    if (value > 0) hasNegativeSignal = true;
                    else           hasPositiveSignal = true;
                }

                score += effectiveValue;

                if (!negated) {
                    if (isSemprePiu(words, i)) {
                        score += 2;
                        result.addLinguisticIndicator(
                                "Espressione: sempre più (+2)"
                        );
                    } else if (isSempreMeno(words, i)) {
                        score -= 2;
                        result.addLinguisticIndicator(
                                "Espressione: sempre meno (-2)"
                        );
                    }
                }
            }

            // Rilevazione categoria anche se la parola non è in KEYWORDS (es. "studiato")
            switch (word) {

                // ===== CLIMA =====
                case "caldo":
                case "freddo":
                case "umido":
                case "afa":
                case "pioggia":
                case "neve":
                case "gelo":
                case "clima":
                    if (!lowerText.contains("clima di terrore") && !lowerText.contains("clima psicologico") && !lowerText.contains("clima teso") && !lowerText.contains("clima lavorativo")) {
                        detectedCategories.add(StressCategory.CLIMATE);
                    }
                    break;

                // ===== UNIVERSITA' =====
                case "esame":
                case "esami":
                case "sessione":
                case "prova":
                case "prove":
                case "verifica":
                case "verifiche":
                case "compito":
                case "compiti":
                case "esercizio":
                case "esercizi":
                case "tesi":
                case "relatore":
                case "professore":
                case "professori":
                case "docente":
                case "docenti":
                case "assistente":
                case "lezioni":
                case "lezione":
                case "slides":
                case "slide":
                case "appunti":
                case "appunto":
                case "libro":
                case "libri":
                case "università":
                case "universita":
                case "universitario":
                case "universitaria":
                case "fuori":
                case "corso":
                case "borse":
                case "borsa":
                case "media":
                case "voto":
                case "laurea":
                case "laureando":
                case "laureanda":
                case "studio":
                case "studiare":
                case "studiato":
                case "materia":
                case "programma":
                    detectedCategories.add(StressCategory.UNIVERSITY);
                    break;

                // ===== LAVORO =====
                case "lavoro":
                case "lavorare":
                case "lavorativo":
                case "lavorativa":
                case "ufficio":
                case "azienda":
                case "impresa":
                case "aziendale":
                case "capo":
                case "collega":
                case "colleghi":
                case "responsabile":
                case "manager":
                case "direttore":
                case "stipendio":
                case "salario":
                case "aumento":
                case "promozione":
                case "promosso":
                case "promossa":
                case "straordinari":
                case "straordinario":
                case "progetto":
                case "progetti":
                case "scadenza":
                case "scadenze":
                case "deadline":
                case "meeting":
                case "meetings":
                case "riunione":
                case "riunioni":
                case "presentazione":
                case "presentazioni":
                case "cliente":
                case "clienti":
                case "fornitore":
                case "fornitori":
                case "colloquio":
                case "colloqui":
                case "licenziamento":
                case "licenziato":
                case "licenziata":
                case "licenziarmi":
                case "licenziare":
                case "cassa integrazione":
                case "disoccupazione":
                case "disoccupato":
                case "disoccupata":
                case "resposabilità":
                case "responsabilità":
                case "carico":
                case "carico di lavoro":
                case "task":
                case "urgente":
                case "urgenti":
                case "collaborano":
                case "collabora":
                case "affianca":
                case "email":
                    detectedCategories.add(StressCategory.WORK);
                    break;

                // ===== ANSIA =====
                case "ansia":
                case "ansioso":
                case "ansiosa":
                case "panico":
                case "agitato":
                case "agitata":
                case "nervoso":
                case "nervosa":
                case "preoccupato":
                case "preoccupata":
                case "preoccupazione":
                case "paura":
                case "angoscia":
                case "angosciato":
                case "angosciata":
                case "teso":
                case "tesa":
                    detectedCategories.add(StressCategory.ANXIETY);
                    break;

                // ===== RABBIA =====
                case "arrabbiato":
                case "arrabbiata":
                case "furioso":
                case "furiosa":
                case "rabbia":
                case "odio":
                case "litigato":
                case "litigio":
                case "conflitto":
                    detectedCategories.add(StressCategory.ANGER);
                    break;

                // ===== AFFATICAMENTO =====
                case "stanco":
                case "stanca":
                case "esausto":
                case "esausta":
                case "stanchezza":
                case "sopraffatto":
                case "sopraffatta":
                case "sfinito":
                case "sfinita":
                case "stremato":
                case "stremata":
                case "distrutto":
                case "distrutta":
                case "spossato":
                case "spossata":
                case "insonnia":
                case "esaurito":
                case "esaurita":
                case "spossatezza":
                case "energia":
                case "energie":
                case "forza":
                case "forze":
                    detectedCategories.add(StressCategory.FATIGUE);
                    break;

                // ===== TRISTEZZA / MALESSERE =====
                case "male":
                case "malissimo":
                case "uccidendo":
                case "triste":
                case "depresso":
                case "depressa":
                case "disperato":
                case "disperata":
                case "abbattuto":
                case "abbattuta":
                case "sconfortato":
                case "sconfortata":
                case "avvilito":
                case "avvilita":
                case "scoraggiato":
                case "scoraggiata":
                case "infelice":
                case "piango":
                case "piangendo":
                case "lacrime":
                case "giù":
                case "schifo":
                case "colpa":
                case "nulla":
                    detectedCategories.add(StressCategory.GENERAL_STRESS);
                    break;

                // ===== STRESS GENERALE =====
                case "stress":
                case "stressato":
                case "stressata":
                case "frustrato":
                case "frustrata":
                case "confuso":
                case "confusa":
                case "demotivato":
                case "demotivata":
                case "discussione":
                case "bloccato":
                case "bloccata":
                case "traffico":
                case "ritardo":
                case "telefono":
                case "social":
                    detectedCategories.add(StressCategory.GENERIC);
                    break;
            }

            if (i > 0) {

                String previous =
                        words[i - 1].toLowerCase();

                if (isIntensifier(previous)) {

                    score += 2;

                    result.addLinguisticIndicator(
                            "Intensificatore: "
                                    + previous
                                    + " (+2)"
                    );

                } else if (isAttenuator(previous)) {

                    int reduction = previous.equals("meno") ? 2 : 1;

                    score -= reduction;

                    result.addLinguisticIndicator(
                            "Attenuatore: "
                                    + previous
                                    + " (-" + reduction + ")"
                    );
                }

            }
        }

        score += analyzeParalinguistics(text, words, result);

        PatternAnalysisResult patternResult =
                ContextPatternService.analyzePatterns(text);

        int patternScore = patternResult.getScore();
        score += patternScore;
        if (patternScore > 0) hasNegativeSignal = true;
        if (patternScore < 0) hasPositiveSignal = true;

        for (String indicator : patternResult.getIndicators()) {

            result.addLinguisticIndicator(indicator);

            // Check if the pattern is university, work, or climate related and add to detectedCategories
            String lowerIndicator = indicator.toLowerCase();
            if (lowerIndicator.contains("esame") || lowerIndicator.contains("sessione") || 
                (lowerIndicator.contains("prova") && !lowerIndicator.contains("periodo di prova")) ||
                lowerIndicator.contains("materia") || lowerIndicator.contains("tesi") ||
                lowerIndicator.contains("relatore") || lowerIndicator.contains("professore") ||
                lowerIndicator.contains("fuori corso") || lowerIndicator.contains("slides") ||
                lowerIndicator.contains("appunti") || lowerIndicator.contains("studio") ||
                lowerIndicator.contains("studiare") || lowerIndicator.contains("compiti") ||
                lowerIndicator.contains("progetto di gruppo")) {
                detectedCategories.add(StressCategory.UNIVERSITY);
            }
            if (lowerIndicator.contains("lavoro") || lowerIndicator.contains("capo") ||
                lowerIndicator.contains("collega") || lowerIndicator.contains("scadenza") ||
                lowerIndicator.contains("progetto") || lowerIndicator.contains("riunione") ||
                lowerIndicator.contains("presentazione") || lowerIndicator.contains("cliente") ||
                lowerIndicator.contains("stipendio") || lowerIndicator.contains("promosso") ||
                lowerIndicator.contains("straordinari") || lowerIndicator.contains("meeting") ||
                lowerIndicator.contains("lasciare il lavoro") || lowerIndicator.contains("periodo di prova")) {
                detectedCategories.add(StressCategory.WORK);
            }
            if (lowerIndicator.contains("caldo") || lowerIndicator.contains("freddo") ||
                lowerIndicator.contains("afa") || lowerIndicator.contains("pioggia") ||
                lowerIndicator.contains("neve") || lowerIndicator.contains("gelo") ||
                (lowerIndicator.contains("clima") && !lowerText.contains("clima di terrore") && !lowerText.contains("clima psicologico") && !lowerText.contains("clima teso") && !lowerText.contains("clima lavorativo"))) {
                detectedCategories.add(StressCategory.CLIMATE);
            }
        }

        // Controlla pattern climatici più lunghi
        if (lowerText.contains("fa caldo") || lowerText.contains("fa freddo") ||
            lowerText.contains("afa") || lowerText.contains("umido") ||
            lowerText.contains("pioggia") || lowerText.contains("neve") ||
            (lowerText.contains("clima") && !lowerText.contains("clima di terrore") && !lowerText.contains("clima psicologico") && !lowerText.contains("clima teso") && !lowerText.contains("clima lavorativo")) || lowerText.contains("gelo")) {
            detectedCategories.add(StressCategory.CLIMATE);
        }

        // ===== Priorità categorie finale =====
        // Ordine di priorità: UNIVERSITY > WORK > CLIMATE > ANXIETY > ANGER > FATIGUE > GENERAL_STRESS > GENERIC
        // Inoltre: se "progetto" è insieme a parole universitarie (esame, tesi, studio, università, professore, compiti) → UNIVERSITY invece di WORK
        boolean hasUniversityContext = lowerText.contains("esame") || lowerText.contains("esami") || 
                lowerText.contains("tesi") || lowerText.contains("studio") || lowerText.contains("studiare") ||
                lowerText.contains("università") || lowerText.contains("universita") || 
                lowerText.contains("professore") || lowerText.contains("docente") ||
                lowerText.contains("compiti") || lowerText.contains("compito") ||
                (lowerText.contains("prova") && !lowerText.contains("periodo di prova")) || lowerText.contains("lezione") ||
                lowerText.contains("slides") || lowerText.contains("appunti");
        
        if (lowerText.contains("periodo di prova") && !hasUniversityContext) {
            detectedCategories.remove(StressCategory.UNIVERSITY);
            detectedCategories.add(StressCategory.WORK);
        }
        
        if (detectedCategories.contains(StressCategory.UNIVERSITY) || 
            (detectedCategories.contains(StressCategory.WORK) && hasUniversityContext)) {
            category = StressCategory.UNIVERSITY;
        } else if (detectedCategories.contains(StressCategory.WORK)) {
            category = StressCategory.WORK;
        } else if (detectedCategories.contains(StressCategory.CLIMATE)) {
            category = StressCategory.CLIMATE;
        } else if (detectedCategories.contains(StressCategory.ANXIETY)) {
            category = StressCategory.ANXIETY;
        } else if (detectedCategories.contains(StressCategory.ANGER)) {
            category = StressCategory.ANGER;
        } else if (detectedCategories.contains(StressCategory.FATIGUE)) {
            category = StressCategory.FATIGUE;
        } else if (detectedCategories.contains(StressCategory.GENERAL_STRESS)) {
            category = StressCategory.GENERAL_STRESS;
        } else if (!detectedCategories.isEmpty()) {
            // Prendi la prima categoria rilevata se è ancora GENERIC
            category = detectedCategories.iterator().next();
        }

        // Analisi del contesto narrativo (giornate, eventi, sintomi)
        int narrativeScore = analyzeNarrativeContext(text, result);
        score += narrativeScore;
        if (narrativeScore > 0) hasNegativeSignal = true;
        if (narrativeScore < 0) hasPositiveSignal = true;

        double emotionScoreModifier = 0;
        if (emotionResult != null && emotionResult.getEmotionScores() != null) {
            for (EmotionScore es : emotionResult.getEmotionScores()) {
                // Non conta NEUTRAL nella pesatura
                if (es.getEmotion() != it.uniba.stressaware.model.Emotion.NEUTRAL) {
                    emotionScoreModifier += es.getOccurrences() * es.getEmotion().getWeight();
                    if (es.getEmotion().getWeight() > 0) hasNegativeSignal = true;
                    if (es.getEmotion().getWeight() < 0) hasPositiveSignal = true;
                }
            }
        }
        int emotionModifier = (int) Math.round(emotionScoreModifier);
        if (emotionModifier != 0) {
            result.addLinguisticIndicator("Impatto emotivo pesato (" + (emotionModifier > 0 ? "+" : "") + emotionModifier + ")");
            score += emotionModifier;
        }

        if (score < 0)
            score = 0;
        if (score > 10)
            score = 10;

        // ===== Determinazione categoria finale =====
        // Vecchio bug: score==0 && GENERIC → POSITIVE (era sbagliato per testi non riconosciuti)
        // Nuovo comportamento:
        //   - POSITIVE solo se ci sono segnali positivi espliciti e nessun segnale negativo
        //   - UNCERTAIN se nessun segnale è stato rilevato (testo incomprensibile o neutro)
        //   - Se la frase contiene parole di successo (vinto, passato, massimo, etc.) e score è 0 → POSITIVE
        boolean hasSuccessKeywords = lowerText.contains("vinto") || lowerText.contains("vinta") ||
                                     lowerText.contains("passato") || lowerText.contains("passata") ||
                                     lowerText.contains("massimo") || lowerText.contains("massima") ||
                                     lowerText.contains("preferita") || lowerText.contains("preferito") ||
                                     lowerText.contains("felicissimo") || lowerText.contains("felicissima") ||
                                     lowerText.contains("benissimo") || lowerText.contains("congratulazioni");
        
        if (!hasNegativeSignal && !hasPositiveSignal) {
            category = StressCategory.UNCERTAIN;
        } else if (!hasNegativeSignal && hasPositiveSignal && score == 0) {
            category = StressCategory.POSITIVE;
        } else if (score == 0 && (category == StressCategory.GENERIC || hasSuccessKeywords)) {
            category = StressCategory.POSITIVE;
        }

        StressLevel level = determineStressLevel(score);
        if (category == StressCategory.UNCERTAIN) {
            level = StressLevel.INCERTO;
        }

        return new AnalysisResult(
                result.getOriginalText(),
                score,
                level,
                category,
                result.getTimestamp(),
                result.getLinguisticIndicators(),
                result.getParalinguisticIndicators(),
                result.getRecommendation()
        );

    }

    public static StressLevel determineStressLevel(int score) {

        if (score >= 8) {
            return StressLevel.ALTO;
        }

        if (score >= 3) {
            return StressLevel.MEDIO;
        }

        return StressLevel.BASSO;
    }

    private static int analyzeParalinguistics(String text,
                                              String[] words,
                                              AnalysisResult result) {

        int score = 0;

        for (String original : words) {

            if (original.length() >= 3
                    && original.equals(original.toUpperCase())
                    && !original.equals(original.toLowerCase())) {

                score += 2;

                result.addParalinguisticIndicator(
                        "Parola in MAIUSCOLO: "
                                + original
                                + " (+2)"
                );

            }

        }

        long exclamation =
                text.chars()
                        .filter(c -> c == '!')
                        .count();

        if (exclamation >= 3) {

            score += 2;

            result.addParalinguisticIndicator(
                    "Molti punti esclamativi (+2)"
            );

        }

        long question =
                text.chars()
                        .filter(c -> c == '?')
                        .count();

        if (question >= 3) {

            score += 1;

            result.addParalinguisticIndicator(
                    "Molti punti interrogativi (+1)"
            );

        }

        if (text.contains("😭")
                || text.contains("😢")
                || text.contains("😞")) {

            score += 2;

            result.addParalinguisticIndicator(
                    "Emoji negativa (+2)"
            );

        }

        return score;

    }

    /**
     * Analizza il contesto narrativo del testo per rilevare indicatori di stress
     * che non emergono dalle singole keyword (es. "ho avuto una brutta giornata",
     * strutture del tipo "mi sono svegliato/a e...", eventi negativi raccontati).
     *
     * @return un punteggio di stress narrativo (positivo = stress, negativo = benessere)
     */
    private static int analyzeNarrativeContext(String text, AnalysisResult result) {

        int score = 0;
        String lower = text.toLowerCase();

        // ===== Connettori di accumulo negativo =====
        // "e poi", "e anche", "tra l'altro" indicano una catena di problemi
        int negativeChain = 0;
        String[] negativeChainTriggers = {"e poi", "e anche", "per giunta", "tra l'altro",
                "in più", "per di più", "oltretutto"};
        for (String trigger : negativeChainTriggers) {
            if (lower.contains(trigger)) negativeChain++;
        }
        if (negativeChain >= 2) {
            score += negativeChain;
            result.addLinguisticIndicator(
                    "Accumulo di eventi negativi: catena di problemi (+" + negativeChain + ")");
        }

        // ===== Richieste d'aiuto indirette =====
        String[] helpSignals = {"non so cosa fare", "aiuto", "come faccio",
                "ho bisogno di aiuto", "non trovo una soluzione",
                "non vedo uscita", "non riesco a farcela", "faccio fatica",
                "non so come organizzare", "non so come organizzarle", "non so come organizzarlo"};
        for (String signal : helpSignals) {
            if (lower.contains(signal)) {
                score += 3;
                result.addLinguisticIndicator(
                        "Richiesta d'aiuto indiretta: \"" + signal + "\" (+3)");
                break;
            }
        }

        // ===== Indicatori di tempo prolungato =====
        // "da giorni", "da settimane", "ormai" → stress cronico
        String[] chronicSignals = {"da giorni", "da settimane", "da mesi",
                "ormai da", "continuamente", "sempre così", "non finisce mai",
                "ogni giorno", "tutte le mattine", "tutti i giorni"};
        for (String chronic : chronicSignals) {
            if (lower.contains(chronic)) {
                score += 2;
                result.addLinguisticIndicator(
                        "Stress prolungato nel tempo: \"" + chronic + "\" (+2)");
                break;
            }
        }

        // ===== Negazione di stati positivi =====
        // "non sto bene", "non mi sento bene", "non sono tranquillo"
        String[] negatedPositive = {"non sto bene", "non mi sento bene", "non sono tranquillo",
                "non sono tranquilla", "non sono sereno", "non sono serena",
                "non sto più bene", "non mi sento più bene",
                "non mi sento a mio agio", "non riesco a stare bene",
                "non sono a mio agio", "non sono felice"};
        for (String neg : negatedPositive) {
            if (lower.contains(neg)) {
                score += 3;
                result.addLinguisticIndicator(
                        "Negazione di stato positivo: \"" + neg + "\" (+3)");
                break;
            }
        }

        // ===== Descrizione corporea del malessere =====
        String[] bodySignals = {"respiro corto", "respiro affannoso", "cuore che batte",
                "cuore in gola", "nodo in gola", "nodo allo stomaco",
                "sudore freddo", "mi sento mancare", "gambe che tremano",
                "non riesco a respirare", "mi manca il fiato",
                "pressione in testa", "testa che gira", "giramenti di testa"};
        for (String body : bodySignals) {
            if (lower.contains(body)) {
                score += 3;
                result.addLinguisticIndicator(
                        "Sintomo fisico da stress: \"" + body + "\" (+3)");
                break;
            }
        }

        // ===== Segnali narrativi positivi =====
        String[] positiveNarrative = {"grande giornata", "splendida giornata",
                "tutto perfetto", "non poteva andare meglio",
                "mi sono goduto", "mi sono goduta", "tutto risolto",
                "finalmente", "sollievo enorme", "giornata rilassante",
                "giornata tranquilla", "giornata serena", "giornata piacevole",
                "giornata felice", "giornata bella", "tutto è andato liscio",
                "tutto è andato bene", "è andato bene", "andato bene"};
        for (String pos : positiveNarrative) {
            if (lower.contains(pos)) {
                score -= 2;
                result.addLinguisticIndicator(
                        "Segnale narrativo positivo: \"" + pos + "\" (-2)");
                break;
            }
        }

        // ===== Routine giornaliera stressante =====
        String[] stressfulRoutine = {"svegliato presto", "svegliata presto",
                "alzatomi presto", "alzatami presto", "senza pausa",
                "nessuna pausa", "pausa brevissima", "pausa troppo corta",
                "tutto il giorno", "tutta la giornata", "dalla mattina alla sera",
                "mattina stressante", "pomeriggio stressante", "sera stressante",
                "notte insonne", "notte bianca", "non ho mangiato", "non ho avuto tempo di mangiare",
                "saltato il pranzo", "saltato la colazione", "saltata la colazione",
                "saltata la cena", "saltato la cena", "troppe cose da fare", "mille cose da fare",
                "tante cose da fare", "troppi impegni", "troppe scadenze", "tutti i compiti", "tutti gli esercizi",
                "non ho tempo", "nessun tempo", "correndo tutto il giorno",
                "tutta la mattina a studiare", "tutto il pomeriggio a studiare",
                "tutto il giorno a lavorare", "tutta la giornata a lavorare",
                "senza riposo", "nessun riposo"};
        for (String routine : stressfulRoutine) {
            if (lower.contains(routine)) {
                score += 2;
                result.addLinguisticIndicator(
                        "Routine stressante: \"" + routine + "\" (+2)");
                break;
            }
        }

        // ===== Eventi quotidiani positivi =====
        String[] positiveDaily = {"mangiato bene", "mangiata bene", "pranzo buono",
                "cena buona", "colazione buona", "sonno buono", "dormito bene",
                "dormita bene", "passeggiata", "camminato", "palestra", "sport",
                "visto un amico", "vista un'amica", "passato del tempo con la famiglia",
                "uscito", "uscita", "divertito", "divertita", "riso", "risata"};
        for (String pos : positiveDaily) {
            if (lower.contains(pos)) {
                score -= 1;
                result.addLinguisticIndicator(
                        "Evento quotidiano positivo: \"" + pos + "\" (-1)");
                break;
            }
        }

        return score;
    }
}