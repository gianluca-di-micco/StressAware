package it.uniba.stressaware.agents;

import it.uniba.stressaware.model.AnalysisResult;
import it.uniba.stressaware.service.AgentUtils;
import it.uniba.stressaware.service.DFUtils;
import it.uniba.stressaware.service.StressAnalyzer;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class StressAnalysisAgent extends Agent {

    @Override
    protected void setup() {

        System.out.println(getLocalName() + " avviato.");

        AgentUtils.registerService(
                this,
                "stress-analysis",
                "Stress Analysis Service"
        );

        addBehaviour(new CyclicBehaviour() {

            @Override
            public void action() {

                ACLMessage msg = receive();

                if (msg == null) {
                    block();
                    return;
                }

                AnalysisResult result;
                try {
                    result = StressAnalyzer.analyze(msg.getContent());
                } catch (Exception ex) {
                    System.err.println("[StressAnalysisAgent] Errore durante l'analisi: " + ex.getMessage());
                    ex.printStackTrace();
                    block(500);
                    return;
                }

                System.out.println();
                System.out.println("======================================");
                System.out.println("         ANALISI DEL TESTO");
                System.out.println("======================================");

                System.out.println("Testo:");
                System.out.println(result.getOriginalText());

                System.out.println();

                System.out.println("Indicatori linguistici:");

                if (result.getLinguisticIndicators().isEmpty()) {

                    System.out.println(" - Nessuno");

                } else {

                    for (String indicator :
                            result.getLinguisticIndicators()) {

                        System.out.println(" ✓ " + indicator);

                    }

                }

                System.out.println();

                System.out.println("Indicatori paralinguistici:");

                if (result.getParalinguisticIndicators().isEmpty()) {

                    System.out.println(" - Nessuno");

                } else {

                    for (String indicator :
                            result.getParalinguisticIndicators()) {

                        System.out.println(" ✓ " + indicator);

                    }

                }

                System.out.println();

                System.out.println("Stress Score : "
                        + result.getStressScore());

                System.out.println("Livello      : "
                        + result.getStressLevel());

                System.out.println("======================================");

                AID recommendation =
                        DFUtils.findAgent(
                                myAgent,
                                "recommendation"
                        );

                if (recommendation != null) {

                    ACLMessage response =
                            new ACLMessage(ACLMessage.INFORM);

                    response.addReceiver(recommendation);

                    // Invia: score;level;category;text;indicatorsLinguistici
                    String indicators = String.join("|", result.getLinguisticIndicators());
                    response.setContent(
                            result.getStressScore()
                                    + ";"
                                    + result.getStressLevel()
                                    + ";"
                                    + result.getStressCategory()
                                    + ";"
                                    + result.getOriginalText()
                                    + ";"
                                    + indicators
                    );

                    send(response);

                }

            }

        });

    }

}