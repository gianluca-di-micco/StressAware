package it.uniba.stressaware.agents;

import it.uniba.stressaware.service.AgentUtils;
import it.uniba.stressaware.service.CsvManager;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.List;

public class MonitoringAgent extends Agent {

    @Override
    protected void setup() {

        System.out.println(getLocalName() + " avviato.");

        AgentUtils.registerService(
                this,
                "monitoring",
                "Monitoring Service"
        );

        addBehaviour(new CyclicBehaviour() {

            @Override
            public void action() {

                ACLMessage msg = receive();

                if (msg == null) {
                    block();
                    return;
                }

                String[] parts = msg.getContent().split(";", 5);

                int score = Integer.parseInt(parts[0]);
                String level = parts[1];
                String category = parts[2];
                String originalText = parts[3];
                String advice = parts[4];

                // Salva la nuova analisi
                CsvManager.saveRecord(score, level, category, originalText, advice);

                List<Integer> history = CsvManager.loadScores();

                List<String> behaviors =
                        CsvManager.detectBehaviorPatterns(history);

                System.out.println();
                System.out.println("===== DEBUG BEHAVIOR =====");
                System.out.println("Behaviors = " + behaviors);
                System.out.println("==========================");

                // Ricarica lo storico aggiornato
                history = CsvManager.loadScores();

                System.out.println();
                System.out.println("===== DEBUG HISTORY =====");
                System.out.println(history);
                System.out.println("=========================");

                // Calcola media complessiva
                double average = history.stream()
                        .mapToInt(Integer::intValue)
                        .average()
                        .orElse(0);

                // Trend rispetto all'analisi precedente
                String lastVariation = "→ STABILE";

                if (history.size() >= 2) {

                    int previous = history.get(history.size() - 2);

                    if (score > previous) {
                        lastVariation = "↑ IN AUMENTO";
                    } else if (score < previous) {
                        lastVariation = "↓ IN DIMINUZIONE";
                    }

                }

                Double averageLast5 = CsvManager.getAverageLastScores(5);
                String averageMessage = buildAverageMessage(score, averageLast5);
                String trendMessage = buildTrendMessage(history, averageLast5);

                // Stampe a console
                printRecentTrendDetails(score, history, averageLast5);
                printMonitoringReport(history.size(), level, score, average, lastVariation, trendMessage, averageMessage);
                printAlerts(behaviors);

                System.out.println();
                System.out.println("Storico aggiornato correttamente.");
                System.out.println("======================================");

            }

        });

    }

    // ─── Metodi Helper per la Pulizia del Codice ───────────────────

    private String buildTrendMessage(List<Integer> history, Double averageLast5) {
        List<Integer> lastScores = CsvManager.getLastScores(5);
        if (lastScores.size() < 5) {
            return "";
        }

        String trendLast5 = CsvManager.calculateTrendFromHistory(history);

        switch (trendLast5) {

            case "IN AUMENTO":
                if (averageLast5 != null && averageLast5 >= 8) {
                    return "• Nelle ultime analisi il livello di stress rimane molto elevato ed è in aumento.";
                } else {
                    return "• Nelle ultime analisi il livello di stress è in aumento.";
                }

            case "IN DIMINUZIONE":
                if (averageLast5 != null && averageLast5 >= 8) {
                    return "• Nelle ultime analisi il livello di stress mostra un lieve miglioramento, ma rimane ancora elevato.";
                } else {
                    return "• Nelle ultime analisi il livello di stress è in diminuzione.";
                }

            default:
                if (averageLast5 != null && averageLast5 >= 8) {
                    return "• Nelle ultime analisi il livello di stress rimane costantemente elevato.";
                } else {
                    return "• Il livello di stress risulta stabile nelle ultime analisi.";
                }
        }
    }

    private String buildAverageMessage(int score, Double averageLast5) {
        if (averageLast5 == null || averageLast5 <= 0) {
            return "";
        }

        if (score > averageLast5) {
            return "• Il tuo livello di stress è superiore alla tua media recente.";
        } else if (score < averageLast5) {
            return "• Il tuo livello di stress è inferiore alla tua media recente.";
        } else {
            return "• Il tuo livello di stress è in linea con la tua media recente.";
        }
    }

    private void printRecentTrendDetails(int score, List<Integer> history, Double averageLast5) {
        List<Integer> lastScores = CsvManager.getLastScores(5);
        if (lastScores.size() < 5) {
            return;
        }

        String trendLast5 = CsvManager.calculateTrendFromHistory(history);
        String averageComparison = CsvManager.compareWithRecentAverage(score, history);

        System.out.println();

        if (!trendLast5.equals("DATI INSUFFICIENTI")) {
            System.out.println("• Nelle ultime analisi il livello di stress è "
                    + trendLast5.toLowerCase() + ".");
        }

        System.out.println("• " + averageComparison);

        if ("IN AUMENTO".equals(trendLast5) && averageLast5 != null && averageLast5 >= 6) {
            System.out.println();
            System.out.println(">>> ALLARME: trend crescente rilevato.");
        }
    }

    private void printMonitoringReport(int historySize, String level, int score, double average,
                                        String lastVariation, String trendMessage, String averageMessage) {
        System.out.println();
        System.out.println("======================================");
        System.out.println("          MONITORAGGIO");
        System.out.println("======================================");

        System.out.println("Analisi effettuate : " + historySize);
        System.out.println("Stress attuale     : " + level);
        System.out.println("Score attuale      : " + score);
        System.out.printf("Stress medio       : %.2f%n", average);
        System.out.println("Ultima variazione  : " + lastVariation);

        if (!trendMessage.isEmpty()) {
            System.out.println();
            System.out.println(trendMessage);
        }

        if (!averageMessage.isEmpty()) {
            System.out.println(averageMessage);
        }
    }

    private void printAlerts(List<String> behaviors) {
        System.out.println();

        for (String behavior : behaviors) {

            switch (behavior) {

                case "PEGGIORAMENTO":
                    System.out.println("Comportamento rilevato : Peggioramento progressivo");
                    break;

                case "MIGLIORAMENTO":
                    System.out.println("Comportamento rilevato : Miglioramento progressivo");
                    break;

                case "PERSISTENTE_ALTO":
                    System.out.println("Comportamento rilevato : Stress persistentemente elevato");
                    break;

                case "PERSISTENTE_BASSO":
                    System.out.println("Comportamento rilevato : Stress persistentemente basso");
                    break;

                case "ALTALENANTE":
                    System.out.println("Comportamento rilevato : Stress altalenante");
                    break;

                case "STABILE":
                    System.out.println("Comportamento rilevato : Situazione stabile");
                    break;

                case "BURNOUT":
                    System.out.println("Comportamento rilevato : Sindrome da Burnout");
                    break;

                case "STRESS_CRONICO":
                    System.out.println("Comportamento rilevato : Stato di Stress Cronico");
                    break;
            }
        }

        if (behaviors.contains("BURNOUT")) {

            System.out.println();
            System.out.println("======================================");
            System.out.println("!!! ALLARME BURNOUT !!!");
            System.out.println("--------------------------------------");
            System.out.println("Rilevato stato di Burnout per via di livelli di stress costantemente massimi.");
            System.out.println("Prendere IMMEDIATAMENTE un periodo di riposo prolungato.");
            System.out.println("======================================");

        } else if (behaviors.contains("STRESS_CRONICO")) {

            System.out.println();
            System.out.println("======================================");
            System.out.println("!!! ATTENZIONE: STRESS CRONICO !!!");
            System.out.println("--------------------------------------");
            System.out.println("Rilevato stato di stress cronico persistente.");
            System.out.println("Pianificare adeguate attività di recupero giornaliero.");
            System.out.println("======================================");

        } else if (behaviors.contains("PERSISTENTE_ALTO")) {

            System.out.println();
            System.out.println("======================================");
            System.out.println("ALLARME");
            System.out.println("--------------------------------------");
            System.out.println("Lo stress è elevato da diverse analisi consecutive.");
            System.out.println("Si consiglia una pausa prolungata o di parlarne con una persona di fiducia.");
            System.out.println("======================================");

        }

        if (behaviors.contains("PEGGIORAMENTO")) {

            System.out.println();
            System.out.println("======================================");
            System.out.println("ATTENZIONE");
            System.out.println("--------------------------------------");
            System.out.println("Il livello di stress mostra una crescita progressiva.");
            System.out.println("Intervenire adesso può evitare un peggioramento.");
            System.out.println("======================================");

        }
    }

}