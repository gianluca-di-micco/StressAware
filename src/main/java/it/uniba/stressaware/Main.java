package it.uniba.stressaware;

import it.uniba.stressaware.gui.MainFrame;
import it.uniba.stressaware.agents.*;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;

public class Main {

    public static MainFrame frame;

    public static void main(String[] args) {

        Runtime runtime = Runtime.instance();

        frame = new MainFrame();

        Profile profile = new ProfileImpl();
        profile.setParameter(Profile.GUI, "true");

        AgentContainer container = runtime.createMainContainer(profile);

        try {


            AgentController stress =
                    container.createNewAgent("StressAnalysisAgent",
                            StressAnalysisAgent.class.getName(),
                            null);

            AgentController recommendation =
                    container.createNewAgent("RecommendationAgent",
                            RecommendationAgent.class.getName(),
                            null);

            AgentController monitoring =
                    container.createNewAgent("MonitoringAgent",
                            MonitoringAgent.class.getName(),
                            null);

            AgentController gui =
                    container.createNewAgent("GuiAgent",
                            GuiAgent.class.getName(),
                            null);

            //user.start();
            stress.start();
            recommendation.start();
            monitoring.start();
            gui.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}