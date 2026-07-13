package it.uniba.stressaware.service;

import jade.core.AID;
import jade.core.Agent;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;

public class DFUtils {

    public static AID findAgent(Agent agent, String serviceType) {

        try {

            DFAgentDescription template =
                    new DFAgentDescription();

            ServiceDescription sd =
                    new ServiceDescription();

            sd.setType(serviceType);

            template.addServices(sd);

            DFAgentDescription[] result =
                    DFService.search(agent, template);

            if (result.length > 0) {

                return result[0].getName();

            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return null;

    }

}