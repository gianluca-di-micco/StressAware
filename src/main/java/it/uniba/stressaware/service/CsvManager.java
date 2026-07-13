package it.uniba.stressaware.service;

import java.io.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.List;

public class CsvManager {

    private static final String FILE_NAME = "history.csv";

    public static void saveRecord(int score,
                                  String level,
                                  String category,
                                  String originalText,
                                  String advice) {

        try {

            File file = new File(FILE_NAME);

            boolean exists = file.exists();

            FileWriter writer = new FileWriter(file, true);

            if (!exists) {
                writer.write("timestamp,score,level,category,text,advice\n");
            }

            String timestamp =
                    LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern(
                                    "yyyy-MM-dd HH:mm:ss"
                            )
                    );

            // Funzione per quotare i campi con virgole o a capo
            String csvLine = String.join(",",
                    escapeCsv(timestamp),
                    escapeCsv(String.valueOf(score)),
                    escapeCsv(level),
                    escapeCsv(category),
                    escapeCsv(originalText),
                    escapeCsv(advice)
            );

            writer.write(csvLine + "\n");
            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        // Se contiene virgole, doppi apici o a capo, quotiamo il campo
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public static List<Integer> loadScores() {

        List<Integer> scores = new ArrayList<>();

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return scores;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;
            reader.readLine(); // skip header

            StringBuilder sb = new StringBuilder();
            boolean inQuotes = false;

            while ((line = reader.readLine()) != null) {

                if (!inQuotes && line.isBlank()) continue;

                if (sb.length() > 0) {
                    sb.append("\n"); // append new line if continuing
                }
                sb.append(line);

                int quoteCount = 0;
                for (int i = 0; i < sb.length(); i++) {
                    if (sb.charAt(i) == '\"') {
                        quoteCount++;
                    }
                }

                if (quoteCount % 2 != 0) {
                    inQuotes = true;
                    continue; // string is not finished, wait for next line
                } else {
                    inQuotes = false;
                }

                String[] parts = parseCsvLine(sb.toString());

                if (parts.length >= 3) {
                    try {
                        scores.add(Integer.parseInt(parts[1]));
                    } catch (NumberFormatException ignored) {}
                }
                sb.setLength(0); // reset for next row
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return scores;

    }

    public static Integer getPreviousScore() {

        List<Integer> scores = loadScores();

        if (scores.isEmpty()) {
            return null;
        }

        return scores.get(scores.size() - 1);
    }

    public static Double getAverageLastScores(int n) {

        List<Integer> scores = loadScores();

        if (scores.size() < 2) {
            return null;
        }

        int end = scores.size() - 1; // esclude il valore corrente
        int start = Math.max(0, end - n);

        double sum = 0;

        for (int i = start; i < end; i++) {
            sum += scores.get(i);
        }

        return sum / (end - start);
    }

    public static List<Integer> getLastScores(int n) {

        List<Integer> scores = loadScores();

        if (scores.size() <= n) {
            return scores;
        }

        return scores.subList(scores.size() - n, scores.size());

    }

    public static String calculateTrendFromHistory(List<Integer> history) {

        if (history.size() < 5) {
            return "DATI INSUFFICIENTI";
        }

        List<Integer> last =
                history.subList(history.size() - 5, history.size());

        boolean increasing = true;
        boolean decreasing = true;

        for (int i = 1; i < last.size(); i++) {

            if (last.get(i) < last.get(i - 1)) {
                increasing = false;
            }

            if (last.get(i) > last.get(i - 1)) {
                decreasing = false;
            }
        }

        if (increasing) {
            return "IN AUMENTO";
        }

        if (decreasing) {
            return "IN DIMINUZIONE";
        }

        return "STABILE";
    }

    public static String compareWithRecentAverage(int currentScore,
                                                  List<Integer> history) {

        if (history.size() < 2) {
            return "Non ci sono ancora abbastanza dati per un confronto.";
        }

        int start = Math.max(0, history.size() - 6);

        double average = history.subList(start, history.size() - 1)
                .stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);

        if (currentScore > average + 1) {
            return "Il tuo livello di stress è superiore alla tua media recente.";
        }

        if (currentScore < average - 1) {
            return "Il tuo livello di stress è inferiore alla tua media recente.";
        }

        return "Il tuo livello di stress è in linea con la tua media recente.";
    }

    public static List<String> detectBehaviorPatterns(List<Integer> history) {

        List<String> behaviors = new ArrayList<>();

        if (history.size() < 5) {
            return behaviors;
        }

        List<Integer> last =
                history.subList(history.size() - 5, history.size());

        // =========================
        // Persistente ALTO
        // =========================

        boolean persistentHigh = true;

        for (int score : last) {

            if (score < 8) {
                persistentHigh = false;
                break;
            }

        }

        if (persistentHigh) {
            behaviors.add("PERSISTENTE_ALTO");
        }

        // =========================
        // Persistente BASSO
        // =========================

        boolean persistentLow = true;

        for (int score : last) {

            if (score > 2) {
                persistentLow = false;
                break;
            }

        }

        if (persistentLow) {
            behaviors.add("PERSISTENTE_BASSO");
        }

        // =========================
        // Peggioramento
        // =========================

        boolean increasing = true;

        for (int i = 1; i < last.size(); i++) {

            if (last.get(i) <= last.get(i - 1)) {
                increasing = false;
                break;
            }

        }

        if (increasing) {
            behaviors.add("PEGGIORAMENTO");
        }

        // =========================
        // Miglioramento
        // =========================

        boolean decreasing = true;

        for (int i = 1; i < last.size(); i++) {

            if (last.get(i) >= last.get(i - 1)) {
                decreasing = false;
                break;
            }

        }

        if (decreasing) {
            behaviors.add("MIGLIORAMENTO");
        }

        // =========================
        // Altalenante
        // =========================

        int changes = 0;

        for (int i = 1; i < last.size(); i++) {

            if (Math.abs(last.get(i) - last.get(i - 1)) >= 5) {
                changes++;
            }

        }

        if (changes >= 3) {
            behaviors.add("ALTALENANTE");
        }

        // =========================
        // Burnout & Stress Cronico
        // =========================
        int n = history.size() >= 7 ? 7 : 5;
        if (history.size() >= 5) {
            List<Integer> lastN = history.subList(history.size() - n, history.size());
            double avgN = lastN.stream().mapToInt(Integer::intValue).average().orElse(0);
            if (avgN >= 7.5) {
                behaviors.add("BURNOUT");
            } else if (avgN >= 5.0) {
                boolean noRecovery = true;
                for (int s : lastN) {
                    if (s < 4) {
                        noRecovery = false;
                        break;
                    }
                }
                if (noRecovery) {
                    behaviors.add("STRESS_CRONICO");
                }
            }
        }

        return behaviors;
    }

    /**
     * Returns all records from history.csv as a list of String arrays:
     * [0]=timestamp, [1]=score, [2]=level, [3]=category, [4]=text, [5]=advice.
     * The list is ordered from newest to oldest.
     */
    public static List<String[]> loadRecords() {

        List<String[]> records = new ArrayList<>();

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return records;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;
            reader.readLine(); // skip header

            StringBuilder sb = new StringBuilder();
            boolean inQuotes = false;

            while ((line = reader.readLine()) != null) {

                if (!inQuotes && line.isBlank()) continue;

                if (sb.length() > 0) {
                    sb.append("\n");
                }
                sb.append(line);

                int quoteCount = 0;
                for (int i = 0; i < sb.length(); i++) {
                    if (sb.charAt(i) == '\"') {
                        quoteCount++;
                    }
                }

                if (quoteCount % 2 != 0) {
                    inQuotes = true;
                    continue;
                } else {
                    inQuotes = false;
                }

                String[] parts = parseCsvLine(sb.toString());

                if (parts.length >= 3) {
                    records.add(parts);
                }
                sb.setLength(0);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // newest first
        java.util.Collections.reverse(records);

        return records;
    }

    private static String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '\"') {
                    current.append('\"');
                    i++; // skip escaped quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result.toArray(new String[0]);
    }

    public static int getLastScore() {

        List<Integer> scores = loadScores();

        if (scores.isEmpty()) {
            return 0;
        }

        return scores.get(scores.size() - 1);
    }

    public static String getLastLevel() {
        List<String[]> records = loadRecords();
        if (records.isEmpty()) {
            return "-";
        }
        String[] newestRecord = records.get(0);
        if (newestRecord.length >= 3) {
            return newestRecord[2];
        }
        return "-";
    }

    public static String getLastTrend() {

        List<Integer> scores = loadScores();

        if (scores.size() < 2) {
            return "→ STABILE";
        }

        int last = scores.get(scores.size() - 1);
        int previous = scores.get(scores.size() - 2);

        if (last > previous)
            return "↑ IN AUMENTO";

        if (last < previous)
            return "↓ IN DIMINUZIONE";

        return "→ STABILE";
    }

}