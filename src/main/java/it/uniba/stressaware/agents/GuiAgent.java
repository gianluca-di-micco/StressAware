package it.uniba.stressaware.agents;

import it.uniba.stressaware.model.DashboardData;
import it.uniba.stressaware.service.DashboardService;
import jade.lang.acl.MessageTemplate;
import it.uniba.stressaware.Main;
import it.uniba.stressaware.gui.StressChartFrame;
import it.uniba.stressaware.service.AgentUtils;
import it.uniba.stressaware.service.DFUtils;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import javax.swing.*;

public class GuiAgent extends Agent {

    private int lastScore = -1; // Memorizziamo l'ultimo score per evitare aggiornamenti inutili

    @Override
    protected void setup() {

        addBehaviour(new CyclicBehaviour() {

            @Override
            public void action() {

                block();
            }

        });

        // Non usiamo più un timer, ma aggiorniamo la GUI solo quando arrivano nuovi messaggi da RecommendationAgent
        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                System.out.println("[GuiAgent] In attesa di messaggi GUI_UPDATE...");
                ACLMessage msg = receive(MessageTemplate.MatchConversationId("GUI_UPDATE"));
                if (msg != null) {
                    System.out.println("[GuiAgent] Ricevuto messaggio GUI_UPDATE: " + msg.getContent());
                    updateDashboard();
                } else {
                    System.out.println("[GuiAgent] Nessun messaggio, block()");
                    block();
                }
            }
        });

        AgentUtils.registerService(
                this,
                "gui",
                "GUI Service"
        );

        System.out.println(getLocalName() + " avviato.");

        // Pulsante Analizza
        Main.frame.getAnalyzeButton().addActionListener(e -> {

            String text = Main.frame.getInputText().trim();

            if (text.isEmpty()) {
                JOptionPane.showMessageDialog(
                        Main.frame,
                        "Inserisci un testo.",
                        "Attenzione",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Cerca StressAnalysisAgent ogni volta che serve
            AID stressAgent = DFUtils.findAgent(GuiAgent.this, "stress-analysis");
            if (stressAgent != null) {
                System.out.println("[GuiAgent] Trovato StressAnalysisAgent, invio richiesta");
                ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
                msg.addReceiver(stressAgent);
                msg.setContent(text);
                send(msg);

                Main.frame.clearInput();
            } else {
                System.out.println("[GuiAgent] StressAnalysisAgent NON TROVATO!");
                JOptionPane.showMessageDialog(
                        Main.frame,
                        "StressAnalysisAgent non trovato."
                );
            }

        });

        Main.frame.getDashboardButton().addActionListener(e -> StressChartFrame.showDashboard());
    }

    private void updateDashboard() {
        System.out.println("[GuiAgent] updateDashboard() chiamato!");
        DashboardData data = DashboardService.getDashboard();
        System.out.println("[GuiAgent] DashboardData: " + data);
        if (data == null) return;

        System.out.println("[GuiAgent] Score attuale: " + data.getCurrentScore() + ", lastScore: " + lastScore);

        // Aggiorniamo sempre, perché anche se score è uguale, level/category/consigli potrebbero cambiare!
        lastScore = data.getCurrentScore();

        String ts = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        SwingUtilities.invokeLater(() -> {
            System.out.println("[GuiAgent] Aggiornamento GUI...");
            // Salviamo le posizioni delle scrollbar prima di aggiornare
            int inputScrollPos = Main.frame.getInputVerticalScrollPosition();
            int indicatorsScrollPos = Main.frame.getIndicatorsVerticalScrollPosition();
            int adviceScrollPos = Main.frame.getAdviceVerticalScrollPosition();

            // Aggiorniamo i dati
            Main.frame.setStressScore(data.getCurrentScore());
            Main.frame.setStressLevel(data.getCurrentLevel());
            Main.frame.setCategory(data.getCurrentCategory());
            Main.frame.setAdvice(data.getAdvice());
            Main.frame.setIndicators(data.getLinguisticIndicators());
            Main.frame.setTimestamp(ts);

            // Ripristiniamo le posizioni delle scrollbar
            Main.frame.setInputVerticalScrollPosition(inputScrollPos);
            Main.frame.setIndicatorsVerticalScrollPosition(indicatorsScrollPos);
            Main.frame.setAdviceVerticalScrollPosition(adviceScrollPos);
            System.out.println("[GuiAgent] GUI aggiornata!");
        });
    }
}
