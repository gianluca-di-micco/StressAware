package it.uniba.stressaware.service;

import jade.core.Agent;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;

public class AgentUtils {

    public static void registerService(
            Agent agent,
            String serviceType,
            String serviceName) {

        try {

            DFAgentDescription dfd =
                    new DFAgentDescription();

            dfd.setName(agent.getAID());

            ServiceDescription sd =
                    new ServiceDescription();

            sd.setType(serviceType);
            sd.setName(serviceName);

            dfd.addServices(sd);

            DFService.register(agent, dfd);

        } catch (Exception e) {

            e.printStackTrace();

        }

    }

}