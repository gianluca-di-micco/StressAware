package it.uniba.stressaware.agents;

import java.time.LocalTime;
import java.util.Arrays;
import it.uniba.stressaware.service.DashboardService;
import it.uniba.stressaware.model.DashboardData;
import it.uniba.stressaware.service.TextToSpeechService;
import it.uniba.stressaware.model.StressCategory;
import it.uniba.stressaware.service.AgentUtils;
import it.uniba.stressaware.service.DFUtils;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class RecommendationAgent extends Agent {

    private int previousScore = -1;
    private String previousLevel = "";

    @Override
    protected void setup() {

        System.out.println(getLocalName() + " avviato.");

        AgentUtils.registerService(
                this,
                "recommendation",
                "Recommendation Service"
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
                StressCategory category =
                        StressCategory.valueOf(parts[2]);
                String text = parts[3];
                String linguisticIndicators = parts.length > 4 ? parts[4] : "";

                java.util.List<Integer> history = it.uniba.stressaware.service.CsvManager.loadScores();
                history.add(score);
                java.util.List<String> behaviors = it.uniba.stressaware.service.CsvManager.detectBehaviorPatterns(history);

                // Converti gli indicatori da stringa | separati a lista
                java.util.List<String> indicatorList = new java.util.ArrayList<>();
                if (!linguisticIndicators.isBlank()) {
                    indicatorList = Arrays.asList(linguisticIndicators.split("\\|"));
                }

                String advice =
                        generateAdvice(score, level, category, text, behaviors);

                DashboardService.update(
                        score,
                        level,
                        category.name(),
                        text,
                        indicatorList,
                        advice
                );

                advice += generateTrendComment(score, level);

                // Cerca GuiAgent ogni volta che serve
                AID guiAgent = DFUtils.findAgent(RecommendationAgent.this, "gui");
                if (guiAgent != null) {
                    System.out.println("[RecommendationAgent] Trovato GuiAgent, invio messaggio GUI_UPDATE");
                    ACLMessage guiMsg =
                            new ACLMessage(ACLMessage.INFORM);

                    guiMsg.setConversationId("GUI_UPDATE");

                    guiMsg.addReceiver(guiAgent);

                    guiMsg.setContent(
                            score + ";"
                                    + level + ";"
                                    + category + ";"
                                    + advice
                    );

                    send(guiMsg);
                } else {
                    System.out.println("[RecommendationAgent] GuiAgent NON TROVATO!");
                }

                System.out.println();
                System.out.println("======================================");
                System.out.println("          RACCOMANDAZIONI");
                System.out.println("======================================");
                System.out.println(advice);
                System.out.println("======================================");

                TextToSpeechService.speak(advice);

                // Cerca MonitoringAgent ogni volta che serve
                AID monitoringAgent = DFUtils.findAgent(RecommendationAgent.this, "monitoring");
                if (monitoringAgent != null) {
                    System.out.println("[RecommendationAgent] Trovato MonitoringAgent, invio messaggio");
                    ACLMessage response =
                            new ACLMessage(ACLMessage.INFORM);

                    response.addReceiver(monitoringAgent);

                    response.setContent(
                            score + ";"
                                    + level + ";"
                                    + category.name() + ";"
                                    + text + ";"
                                    + advice
                    );

                    send(response);
                } else {
                    System.out.println("[RecommendationAgent] MonitoringAgent NON TROVATO!");
                }

            }

        });

    }

    public String generateAdvice(int score,
                                  String level,
                                  StressCategory category,
                                  String text,
                                  java.util.List<String> behaviors) {

        StringBuilder advice = new StringBuilder();
        String lower = text.toLowerCase();
        LocalTime now = LocalTime.now();
        boolean isMorning = now.isBefore(LocalTime.of(12, 0));
        boolean isAfternoon = now.isAfter(LocalTime.of(12, 0)) && now.isBefore(LocalTime.of(18, 0));
        boolean isEvening = now.isAfter(LocalTime.of(18, 0));
        int specificIssuesCount = 0;

        // Verifica se è una frase positiva (score 0 e livello BASSO o POSITIVE)
        boolean isPositive = (score == 0 && "BASSO".equals(level)) || category == StressCategory.POSITIVE;
        
        // Controlla se la frase ha parole che indicano stress (anche se score è 0)
        boolean hasStressKeywords = lower.contains("non ho studiato") || lower.contains("non ho passato") || lower.contains("bocciato") ||
                                    lower.contains("voto basso") || lower.contains("non capisco") || lower.contains("non mi ricordo") ||
                                    lower.contains("bloccato") || lower.contains("non so come") || lower.contains("non ce la faccio") ||
                                    lower.contains("paura") || lower.contains("terribile") || lower.contains("orribile") ||
                                    lower.contains("impossibile") || lower.contains("stressante");
        
        // Controlla se la frase ha parole di completamento/successo (per frasi miste)
        boolean hasCompletionKeywords = lower.contains("finito") || lower.contains("finita") || lower.contains("terminato") ||
                                        lower.contains("terminata") || lower.contains("completato") || lower.contains("completata") ||
                                        lower.contains("anticipo") || lower.contains("concluso") || lower.contains("conclusa");
        
        // Escludi le frasi positive che contengono parole positive, ma non se ci sono parole di stress
        boolean hasPositiveKeywords = lower.contains("bene") || lower.contains("benissimo") || lower.contains("felice") ||
                                      lower.contains("felicissimo") || lower.contains("contento") || lower.contains("contenta") ||
                                      lower.contains("vinto") || lower.contains("vinta") || lower.contains("passato") ||
                                      lower.contains("passata") || lower.contains("massimo") || lower.contains("preferita") ||
                                      lower.contains("preferito") || lower.contains("toccasana");

        if (isPositive || (hasPositiveKeywords && score == 0 && !hasStressKeywords)) {
            // Se è positivo, diamo solo i consigli POSITIVE
            advice.append("Ottimo stato emotivo!\n");
            advice.append("  - Continua a mantenere questo equilibrio\n");
            if (lower.contains("passeggiata") || lower.contains("camminato") || lower.contains("sport") || lower.contains("palestra")) {
                advice.append("  - Continua con l'attività fisica, è ottima per il benessere\n");
            }
            if (lower.contains("amico") || lower.contains("amica") || lower.contains("famiglia")) {
                advice.append("  - Passare tempo con persone care è un toccasana\n");
            }
            if (lower.contains("passato") || lower.contains("passata") || lower.contains("vinto") || lower.contains("vinta")) {
                advice.append("  - Congratulazioni per il tuo risultato!\n");
            }
            // Riconoscimento positivo anche in frasi miste (con score > 0 ma con elementi positivi)
            if (hasCompletionKeywords && score <= 5) {
                advice.append("  - Ottimo lavoro nel completare i tuoi compiti!\n");
            }
            // Consiglio leggero per frasi miste (positive + esame/lavoro)
            if ((lower.contains("esame") || lower.contains("lavoro")) && 
                (lower.contains("domani") || lower.contains("dopodomani"))) {
                advice.append("  - Ricorda di organizzare i tuoi materiali per domani!\n");
            }
            advice.append("\n");
        } else {
            // Se è negativo, procedi con i consigli specifici
            
            // Contiamo i problemi urgenti: relazioni, panico, sonno, trasporto
            int urgentIssuesCount = 0;

            // Controllo per senso di sopraffazione generico (PRIMA DI TUTTO - priorità massima)
            if (lower.contains("non so come farcela") || lower.contains("non so come fare") || 
                lower.contains("giornata terribile") || lower.contains("sopraffatto") || 
                lower.contains("sopraffatta") || lower.contains("non ce la faccio più")) {
                urgentIssuesCount++;
                specificIssuesCount++;
                advice.append("Consiglio per il senso di sopraffazione:\n");
                advice.append("  - Prendi una pausa immediata di 15-30 minuti\n");
                advice.append("  - Fai una lista delle priorità e concentrati su una cosa alla volta\n");
                advice.append("  - Ricorda che è normale sentirsi sopraffatti a volte\n");
                advice.append("  - Non esitare a chiedere aiuto se ne hai bisogno\n\n");
            }

            // Stanchezza (PRIMA di studio/lavoro - priorità alta)
            if (lower.contains("stanco") || lower.contains("stanca") || lower.contains("esausto") || lower.contains("esausta") ||
                lower.contains("affaticato") || lower.contains("non ho più energia") || lower.contains("senza energie")) {
                urgentIssuesCount++;
                specificIssuesCount++;
                // Riconoscimento positivo per completamento anche in frasi miste
                if (hasCompletionKeywords) {
                    advice.append("Ottimo lavoro nel completare i tuoi compiti!\n");
                }
                advice.append("Consiglio per la stanchezza:\n");
                advice.append("  - Dormi almeno 7-8 ore\n");
                advice.append("  - Idratati regolarmente\n");
                if (lower.contains("esausto") || lower.contains("esausta") || lower.contains("non ho più energia")) {
                    advice.append("  - Prendi una pausa significativa per riposarti\n");
                }
                advice.append("\n");
            }

            // Consigli specifici per problemi emotivi (es. fallimento, delusione)
            if (lower.contains("fallito") || lower.contains("fallimento") || lower.contains("non proverò") ||
                lower.contains("non ce la posso fare") || lower.contains("mi arrendo")) {
                urgentIssuesCount++;
                specificIssuesCount++;
                advice.append("Consiglio emotivo:\n");
                advice.append("  - È normale sentirsi così a volte, non definirti per un singolo episodio\n");
                advice.append("  - Prova a parlare di come ti senti con qualcuno di cui ti fidi\n");
                advice.append("  - Se vuoi, puoi iniziare con piccoli passaggi invece di pensare a tutto subito\n\n");
            }

            // Problemi di sonno
            if (lower.contains("non ho dormito") || lower.contains("non dormito") || lower.contains("insonnia") ||
                lower.contains("notte insonne") || lower.contains("notte bianca") || lower.contains("dormito male")) {
                urgentIssuesCount++;
                specificIssuesCount++;
                advice.append("Consiglio per il sonno:\n");
                advice.append("  - Evita schermi almeno 1-2 ore prima di dormire\n");
                advice.append("  - Crea una routine serale ripetitiva (es. leggere un libro, tisana calda)\n");
                if (isEvening) {
                    advice.append("  - Adesso è sera, inizia a prepararti al sonno: metti via il telefono\n");
                }
                advice.append("  - Se il problema persiste per più di 2 settimane, parla con un medico\n\n");
            }

            // Problemi di trasporto
            boolean transportSituationHappened = lower.contains("perso il treno") || lower.contains("perso l'autobus") ||
                                                 (lower.contains("ritardo") && (lower.contains("perduto") || lower.contains("perso")));
            boolean transportGeneral = lower.contains("traffico") || lower.contains("coda") ||
                                       (lower.contains("ritardo") && !transportSituationHappened);

            if (transportSituationHappened) {
                // Situazione già successa: consigli per frustrazione/ansia
                urgentIssuesCount++;
                specificIssuesCount++;
                advice.append("Consiglio per la situazione:\n");
                advice.append("  - Prendi un respiro profondo, puoi solo gestire quello che puoi adesso\n");
                advice.append("  - Se puoi, avvisa tempestivamente la persona con cui hai l'appuntamento/esame\n");
                advice.append("  - Concentrati sul prossimo passo invece di pensare a quello che è successo\n\n");
            } else if (transportGeneral) {
                // Situazione generale o per future
                urgentIssuesCount++;
                specificIssuesCount++;
                advice.append("Consiglio per il trasporto:\n");
                advice.append("  - Prova a partire 10-15 minuti prima per evitare il rush\n");
                advice.append("  - Durante il viaggio, ascolta musica rilassante o un podcast\n\n");
            }

            // Problemi relazionali
            boolean hasUniversityContext = lower.contains("esame") || lower.contains("esami") || lower.contains("voto") ||
                                         lower.contains("studio") || lower.contains("università") || lower.contains("tesi") ||
                                         lower.contains("professore") || lower.contains("docente") || lower.contains("compagno") ||
                                         lower.contains("slides") || lower.contains("appunti") || lower.contains("fuori corso");
            boolean hasWorkContext = lower.contains("lavoro") || lower.contains("ufficio") || lower.contains("capo") ||
                                      lower.contains("collega") || lower.contains("manager") || lower.contains("direttore") ||
                                      lower.contains("stipendio") || lower.contains("promosso") || lower.contains("promossa") ||
                                      lower.contains("progetto") || lower.contains("presentazione") || lower.contains("meeting") ||
                                      lower.contains("riunione") || lower.contains("cliente") || lower.contains("clienti");
            // Relazioni lavorative: relazione specifica con persone lavorative
            boolean isWorkRelationship = (lower.contains("litigato") || lower.contains("litigio") || lower.contains("litiga") ||
                                          lower.contains("discussione") || lower.contains("discussioni") ||
                                          lower.contains("conflitto") || lower.contains("conflitti") ||
                                          lower.contains("non mi capisce") || lower.contains("non mi capiscono")) &&
                                         (lower.contains("collega") || lower.contains("colleghi") || lower.contains("capo") ||
                                          lower.contains("manager") || lower.contains("direttore") || lower.contains("cliente") ||
                                          lower.contains("clienti") || lower.contains("dipendente"));
            // Relazioni universitarie: relazione specifica con persone universitarie
            boolean isUniversityRelationship = (lower.contains("litigato") || lower.contains("litigio") || lower.contains("litiga") ||
                                                lower.contains("discussione") || lower.contains("discussioni") ||
                                                lower.contains("conflitto") || lower.contains("conflitti") ||
                                                lower.contains("non mi capisce") || lower.contains("non mi capiscono")) &&
                                               (lower.contains("professore") || lower.contains("docente") || lower.contains("assistente") ||
                                                lower.contains("relatore") || lower.contains("tutor") || lower.contains("compagno") ||
                                                lower.contains("compagni"));

            if (lower.contains("litigato") || lower.contains("litigio") || lower.contains("litiga") ||
                lower.contains("discussione") || lower.contains("discussioni") || lower.contains("conflitto") || lower.contains("conflitti") ||
                (lower.contains("deluso") && !hasUniversityContext && !hasWorkContext) || lower.contains("tradito") || lower.contains("abbandonato") ||
                lower.contains("non mi capisce") || lower.contains("non mi capiscono") || lower.contains("mi sento solo")) {
                urgentIssuesCount++;
                specificIssuesCount++;
                if (isWorkRelationship) {
                    advice.append("Consiglio per relazioni lavorative:\n");
                    advice.append("  - Prendi del tempo per calmarti prima di parlare\n");
                    advice.append("  - Cerca di essere professionale e rispettoso, anche se sei arrabbiato\n");
                    advice.append("  - Se la situazione è grave, puoi chiedere aiuto al tuo capo o al dipartimento HR\n");
                } else if (isUniversityRelationship) {
                    advice.append("Consiglio per relazioni universitarie:\n");
                    advice.append("  - Prendi del tempo per calmarti prima di parlare\n");
                    advice.append("  - Cerca di comunicare in modo chiaro e rispettoso\n");
                    advice.append("  - Se hai problemi con un professore, puoi chiedere aiuto a un tutor o al dipartimento\n");
                } else {
                    advice.append("Consiglio per relazioni:\n");
                    advice.append("  - Prendi del tempo per calmarti prima di parlare\n");
                    advice.append("  - Quando ti senti pronto, prova a comunicare i tuoi sentimenti con calma\n");
                    if (lower.contains("mi sento solo")) {
                        advice.append("  - Prova a contattare un amico o una persona di cui ti fidi\n");
                    }
                    if (lower.contains("abbandonato")) {
                        advice.append("  - Ricorda che hai persone a cui puoi rivolgerti e che si preoccupano di te\n");
                        advice.append("  - Se la sensazione persiste, considera di parlare con un professionista\n");
                    }
                }
                advice.append("\n");
            }

            // Panico
            if (lower.contains("panico") || lower.contains("sto per impazzire")) {
                urgentIssuesCount++;
                specificIssuesCount++;
                advice.append("Consiglio per il panico:\n");
                advice.append("  - Cerca subito un luogo tranquillo e siediti\n");
                advice.append("  - Respira lentamente: inspira per 4 secondi, trattieni per 2, espira per 6\n");
                advice.append("  - Se la sensazione persiste, chiedi aiuto a qualcuno vicino\n\n");
            }

            // Clima
            boolean hasClimateIssue = lower.contains("fa caldo") || lower.contains("fa freddo") || lower.contains("umido") ||
                                      lower.contains("afa") || lower.contains("pioggia") || lower.contains("neve") ||
                                      lower.contains("clima terribile") || lower.contains("clima pessimo") ||
                                      lower.contains("clima orribile") || lower.contains("gelo") ||
                                      lower.contains("sole cocente") || lower.contains("umidità");
            
            if (hasClimateIssue) {
                specificIssuesCount++;
                advice.append("Consiglio per il clima:\n");
                
                if (lower.contains("fa caldo") || lower.contains("afa") || lower.contains("sole cocente") || lower.contains("caldo insopportabile")) {
                    advice.append("  - Idratati regolarmente con acqua fresca (circa 2 litri al giorno)\n");
                    advice.append("  - Resta in luoghi freschi, evita l'esposizione diretta al sole nelle ore più calde\n");
                    advice.append("  - Indossa abiti leggeri e traspiranti\n");
                }
                
                if (lower.contains("fa freddo") || lower.contains("freddo insopportabile") || lower.contains("gelo")) {
                    advice.append("  - Copriti bene a strati e indossa abiti caldi\n");
                    advice.append("  - Bevi bevande calde (tisane, thè) per riscaldarti\n");
                    advice.append("  - Assicurati che la stanza sia a una temperatura confortevole\n");
                }
                
                if (lower.contains("umido") || lower.contains("umidità")) {
                    advice.append("  - Usa un deumidificatore se l'umidità è troppo elevata\n");
                    advice.append("  - Indossa abiti che permettano alla pelle di respirare\n");
                }
                
                if (lower.contains("pioggia") || lower.contains("tutto bagnato")) {
                    advice.append("  - Assicurati di avere indumenti asciutti a disposizione\n");
                    advice.append("  - Una volta a casa, asciugati bene per evitare raffreddori\n");
                }
                
                if (lower.contains("neve")) {
                    advice.append("  - Indossa scarpe antiscivolo e copriti bene\n");
                    advice.append("  - Evita spostamenti non necessari se la strada è scivolosa\n");
                }
                
                advice.append("\n");
            }

            // Problemi specifici universitari
            boolean isUniversityProblem = false;
            // Voto basso o non passato
            if (lower.contains("voto basso") || lower.contains("non ho passato") || lower.contains("bocciato")) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per l'esame:\n");
                advice.append("  - Non definirti per un singolo voto, è solo un momento\n");
                advice.append("  - Analizza gli errori per capire dove hai sbagliato e come migliorare\n");
                advice.append("  - Parla con il professore per chiedere chiarimenti o consigli\n\n");
            }
            // Materia difficile o non capisco
            if (lower.contains("materia") && (lower.contains("difficile") || lower.contains("impossibile")) || lower.contains("non capisco")) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per la materia:\n");
                advice.append("  - Chiedi aiuto ai compagni o al professore, nessuno nasce esperto\n");
                advice.append("  - Prova a studiare con un gruppo di studio\n");
                advice.append("  - Usa risorse aggiuntive: video online, libri, appunti di altri studenti\n\n");
            }
            // Tesi bloccata
            if (lower.contains("tesi") && lower.contains("non va avanti")) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per la tesi:\n");
                advice.append("  - Parla subito con il tuo relatore per chiarire le difficoltà\n");
                advice.append("  - Dividi il lavoro in piccoli obiettivi invece di pensare a tutto insieme\n");
                advice.append("  - Prendi un piccolo passo ogni giorno, anche 30 minuti\n\n");
            }
            // Relatore non disponibile o non risponde
            if (lower.contains("relatore") && (lower.contains("non mi aiuta") || lower.contains("non disponibile") || lower.contains("non risponde") || lower.contains("email"))) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per la tesi:\n");
                if (lower.contains("email") || lower.contains("non risponde")) {
                    advice.append("  - Recati di persona al ricevimento del professore, le email spesso si perdono\n");
                    advice.append("  - Se l'assenza si prolunga eccessivamente, contatta il coordinatore didattico\n");
                    advice.append("  - Nel frattempo avanza in autonomia con la ricerca bibliografica\n\n");
                } else {
                    advice.append("  - Prova a contattare il relatore con un messaggio specifico e chiaro\n");
                    advice.append("  - Chiedi un appuntamento per discutere i tuoi dubbi\n");
                    advice.append("  - Se possibile, chiedi aiuto anche a un altro professore o tutor\n\n");
                }
            }
            // Fuori corso
            if (lower.contains("fuori corso")) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per l'università:\n");
                advice.append("  - Parla con un tutor o con l'ufficio orientamento per organizzare un piano\n");
                advice.append("  - Concentrati su pochi esami per volta invece di accumularne troppi\n");
                advice.append("  - Ricorda che molti studenti sono fuori corso, non è una vergogna\n\n");
            }
            // Voti che non migliorano e abbandono
            if (lower.contains("lascerò l'università") || lower.contains("voti non migliorano") || lower.contains("abbandonare l'università")) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per il percorso accademico:\n");
                advice.append("  - Non prendere decisioni drastiche sotto forte stress\n");
                advice.append("  - Prenota un colloquio con il servizio di counseling universitario\n");
                advice.append("  - Valuta di cambiare metodo di studio, magari l'attuale non si adatta a te\n\n");
            }
            // Professore e fuori programma
            if (lower.contains("fuori programma") || lower.contains("non ha spiegato bene")) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per l'esame ingiusto:\n");
                advice.append("  - Confrontati con i rappresentanti degli studenti o i colleghi di corso\n");
                advice.append("  - Cerca vecchie prove d'esame per capire lo standard reale del docente\n");
                advice.append("  - Non colpevolizzarti per una bocciatura dovuta a richieste fuori programma\n\n");
            }
            // Slides/appunti insufficienti
            if ((lower.contains("slides") || lower.contains("appunti")) && 
                (lower.contains("non sufficienti") || lower.contains("mancanti") || lower.contains("non so come studiare"))) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per lo studio:\n");
                advice.append("  - Chiedi agli amici/compagni di condividere i loro appunti\n");
                advice.append("  - Chiedi al professore se ci sono materiali aggiuntivi o libri consigliati\n");
                advice.append("  - Prova a cercare video online che spiegano gli argomenti che non capisci\n\n");
            }
            // Professore severo o che mette paura
            if (lower.contains("professore") && (lower.contains("severo") || lower.contains("paura"))) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per il professore:\n");
                advice.append("  - Ricorda che il professore è lì per insegnarti, non per spaventarti\n");
                advice.append("  - Prova a fare una domanda o chiedere un chiarimento, spesso è meno severo di quanto sembra\n");
                advice.append("  - Parla con i tuoi compagni, probabilmente hanno le stesse tue sensazioni\n\n");
            }
            // Progetto di gruppo universitario
            if (lower.contains("progetto di gruppo") || lower.contains("fare tutto io")) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per i lavori di gruppo:\n");
                advice.append("  - Definite ruoli e scadenze chiare per ogni membro del gruppo fin da subito\n");
                advice.append("  - Se qualcuno non collabora, affronta il problema apertamente ma con calma\n");
                advice.append("  - Ricorda che imparare a collaborare è importante quanto l'argomento stesso\n\n");
            }
            // Esame orale, scena muta o terrore
            if (lower.contains("orale") || lower.contains("scena muta") || lower.contains("umiliato") || (lower.contains("esame") && lower.contains("terrorizza"))) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per l'esame orale:\n");
                advice.append("  - Prova a ripetere ad alta voce simulando la situazione d'esame\n");
                advice.append("  - Fai esercizi di respirazione profonda prima di parlare\n");
                advice.append("  - Ricorda che una scena muta può capitare a tutti, non definisce la tua intelligenza\n\n");
            }
            // Sessione estiva, 4 esami, troppi compiti
            if (lower.contains("sessione") || lower.contains("estiva") || (lower.contains("esami") && lower.contains("settimane")) || lower.contains("troppi compiti")) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per la sessione:\n");
                advice.append("  - Non cercare di fare tutto: seleziona le priorità vere per questa sessione\n");
                advice.append("  - Ricorda che accettare un voto più basso a volte salva la salute mentale\n");
                advice.append("  - Fai pause tattiche: studiare 15 ore al giorno riduce solo il rendimento\n\n");
            }
            // Ansia da prestazione, fallimento, ripetere il corso
            if (lower.contains("ansia da prestazione") || lower.contains("fallimento") || lower.contains("rifare questo corso") || lower.contains("incubo")) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per l'ansia accademica:\n");
                advice.append("  - Separa il tuo valore personale dal tuo rendimento accademico\n");
                advice.append("  - Rifare un corso ti darà solo basi più solide per il futuro\n");
                advice.append("  - Concentrati sul processo di apprendimento, non solo sul risultato finale\n\n");
            }
            // Segreteria, burocrazia
            if (lower.contains("segreteria") || lower.contains("burocrazia") || (lower.contains("iscrivere") && lower.contains("rischio"))) {
                isUniversityProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per la burocrazia universitaria:\n");
                advice.append("  - Mantieni la calma: i problemi burocratici si risolvono quasi sempre\n");
                advice.append("  - Recati di persona allo sportello se non ricevi risposta telefonica\n");
                advice.append("  - Contatta i rappresentanti degli studenti per ricevere supporto o indicazioni\n\n");
            }

            // Problemi specifici lavorativi
            boolean isWorkProblem = false;
            // Sovraccarico di responsabilità (specifico) - PRIMA del consiglio generico
            if (lower.contains("responsabilità") && (lower.contains("troppo") || lower.contains("troppe") || 
                lower.contains("eccessivo") || lower.contains("eccessiva") || lower.contains("caricato"))) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per le responsabilità:\n");
                advice.append("  - Impara a dire no quando il carico è eccessivo\n");
                advice.append("  - Delega compiti quando possibile\n");
                advice.append("  - Comunica chiaramente i tuoi limiti ai superiori\n");
                advice.append("  - Ricorda che la qualità è più importante della quantità\n\n");
            }
            // Carico di lavoro eccessivo o troppe responsabilità (generale)
            if ((lower.contains("carico di lavoro") && (lower.contains("eccessivo") || lower.contains("troppo"))) ||
                (lower.contains("responsabilità") && lower.contains("troppo") && !lower.contains("caricato"))) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per il lavoro:\n");
                advice.append("  - Parla con il tuo capo per spiegare che hai troppe cose da fare\n");
                advice.append("  - Priorizza i compiti più urgenti e importanti\n");
                advice.append("  - Non esitare a chiedere aiuto ai colleghi se puoi\n\n");
            }
            // Scadenze (anche con tutte insieme)
            if (lower.contains("scadenza") || lower.contains("scadenze")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per le scadenze:\n");
                advice.append("  - Concentrati su quello che è strettamente necessario per le scadenze più vicine\n");
                advice.append("  - Chiedi al capo se è possibile posticipare alcune cose se davvero non ce la fai\n");
                advice.append("  - Suddividi il lavoro in piccoli passaggi per non sentirti sopraffatto\n\n");
            }
            // Straordinari continui
            if (lower.contains("straordinari") && lower.contains("continui")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per gli straordinari:\n");
                advice.append("  - Parla con il capo per capire se questa situazione è temporanea o permanente\n");
                advice.append("  - Ricorda che il riposo è fondamentale per la tua produttività a lungo termine\n");
                advice.append("  - Se la situazione è insostenibile, valuta alternative\n\n");
            }
            // Task urgenti all'ultimo minuto
            if (lower.contains("task urgenti") || lower.contains("all'ultimo minuto") || lower.contains("aggiungermi task")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per i task urgenti:\n");
                advice.append("  - Chiedi al capo di definire chiaramente le vere priorità per evitare l'effetto 'tutto urgente'\n");
                advice.append("  - Quando arriva una richiesta all'ultimo minuto, chiedi quale altro task può essere posticipato\n");
                advice.append("  - Stabilisci dei confini chiari sull'orario di disconnessione lavorativa\n\n");
            }
            // Progetto bloccato
            if (lower.contains("progetto") && (lower.contains("bloccato") || lower.contains("non so come continuare"))) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per il progetto:\n");
                advice.append("  - Parla con il tuo capo o con i colleghi per chiedere aiuto o chiarimenti\n");
                advice.append("  - Fai una lista dei passaggi che ti bloccano per affrontarli uno alla volta\n");
                advice.append("  - A volte prendersi una pausa aiuta a vedere le cose da un'altra prospettiva\n\n");
            }
            // Presentazione importante
            if (lower.contains("presentazione") && lower.contains("importante")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per la presentazione:\n");
                advice.append("  - Prepara bene i tuoi punti chiave, più sai più ti sentirai sicuro\n");
                advice.append("  - Prova a fare una prova generale davanti a uno specchio o a un amico\n");
                advice.append("  - Ricorda che è normale essere nervosi, spesso è un segno che vuoi fare bene\n\n");
            }
            // Meeting con clienti difficili
            if ((lower.contains("meeting") || lower.contains("riunione")) && (lower.contains("clienti") || lower.contains("cliente")) && lower.contains("difficili")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per i clienti difficili:\n");
                advice.append("  - Prepara bene i punti da discutere prima della riunione\n");
                advice.append("  - Rimani calmo e professionale, anche se l'altra persona si agita\n");
                advice.append("  - Prendi appunti per ricordarti i dettagli importanti\n\n");
            }
            // Riunioni infinite
            if (lower.contains("riunioni") && lower.contains("infinite")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per le riunioni:\n");
                advice.append("  - Chiedi al tuo capo se è possibile partecipare solo alle riunioni che ti riguardano direttamente\n");
                advice.append("  - Proponi di limitare la durata delle riunioni o di usare email per alcuni aggiornamenti\n\n");
            }
            // Capo difficile
            if (lower.contains("capo") && (lower.contains("severo") || lower.contains("non capisce"))) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per il capo:\n");
                advice.append("  - Cerca di comunicare in modo chiaro e calmo\n");
                advice.append("  - Se la situazione è insostenibile, parla con il dipartimento HR\n");
                advice.append("  - Ricorda che il tuo benessere è più importante di un lavoro\n\n");
            }
            // Colleghi che non collaborano / lavoro pesante
            if ((lower.contains("colleghi") || lower.contains("collega")) && (lower.contains("non collaborano") || lower.contains("lavoro più pesante"))) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per i colleghi non collaborativi:\n");
                advice.append("  - Tieni traccia per iscritto delle assegnazioni e del tuo lavoro svolto\n");
                advice.append("  - Comunica in modo assertivo ai colleghi quali sono i confini del tuo ruolo\n");
                advice.append("  - Se il problema persiste, coinvolgi un superiore per riequilibrare i carichi\n\n");
            }
            // Periodo di prova e mancanza di affiancamento
            if (lower.contains("periodo di prova") || lower.contains("nessuno mi affianca")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per il periodo di prova:\n");
                advice.append("  - È normale sentirsi insicuri all'inizio, stai imparando un nuovo ruolo\n");
                advice.append("  - Chiedi proattivamente feedback al tuo manager o a un collega senior\n");
                advice.append("  - Esprimi chiaramente la necessità di avere maggior affiancamento sui processi nuovi\n\n");
            }
            // Non promosso
            if (lower.contains("non sono stato promosso") || lower.contains("non sono stata promossa") || lower.contains("non sono promosso")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per la promozione:\n");
                advice.append("  - Parla con il capo per capire i motivi e cosa puoi migliorare per la prossima volta\n");
                advice.append("  - Non definirti per una sola opportunità, ce ne saranno altre\n");
                advice.append("  - Usa questa esperienza per crescere professionalmente\n\n");
            }
            // Stipendio basso
            if (lower.contains("stipendio") && lower.contains("basso")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per lo stipendio:\n");
                advice.append("  - Se pensi che il tuo stipendio non sia adeguato, prepara un elenco dei tuoi risultati per chiedere un aumento\n");
                advice.append("  - Valuta anche opportunità di lavoro alternative\n\n");
            }
            // Voglio lasciare il lavoro
            if (lower.contains("voglio lasciare il lavoro") || lower.contains("voglio mollare il lavoro")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per il lavoro:\n");
                advice.append("  - Prendi tempo per valutare bene le tue opzioni, non prendere decisioni affrettate per lo stress\n");
                advice.append("  - Parla con qualcuno di cui ti fidi per avere un parere esterno\n");
                advice.append("  - Se decidi di cambiare, inizia a cercare alternative in modo organizzato\n\n");
            }
            // Ambiente Tossico, Capo Abusivo, Meriti Rubati
            if (lower.contains("tossico") || lower.contains("covo di vipere") || (lower.contains("capo") && lower.contains("urla")) || lower.contains("merito del mio lavoro")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per l'ambiente tossico:\n");
                advice.append("  - Documenta sempre il tuo lavoro e le comunicazioni via email\n");
                advice.append("  - Mantieni una distanza emotiva professionale, non farti coinvolgere nelle dinamiche tossiche\n");
                advice.append("  - Se la situazione è grave, contatta HR o valuta seriamente di cercare altrove\n\n");
            }
            // Straordinari non pagati / Sfruttamento
            if (lower.contains("non pagati") || lower.contains("sfruttato") || lower.contains("costringono a fare")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per i limiti lavorativi:\n");
                advice.append("  - È fondamentale far rispettare i confini del proprio orario lavorativo\n");
                advice.append("  - Informati sui tuoi diritti contrattuali e parlane con un sindacato se necessario\n");
                advice.append("  - Ricorda che dire 'no' al lavoro extra non retribuito è un tuo diritto\n\n");
            }
            // Emergenze informatiche, Server giù, Portale bloccato
            if (lower.contains("server") || lower.contains("produzione è andato giù") || (lower.contains("portale") && lower.contains("bloccato")) || lower.contains("sicurezza")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per le emergenze tecniche:\n");
                advice.append("  - La tecnologia può fallire: non farti prendere dal panico personale\n");
                advice.append("  - Segnala subito il problema ai tecnici o ai superiori in modo trasparente\n");
                advice.append("  - Affronta un problema tecnico alla volta procedendo metodicamente\n\n");
            }
            // Micromanagement, mancanza di autonomia
            if (lower.contains("micromanaggia") || lower.contains("autonomia") || lower.contains("fiato sul collo") || lower.contains("scavalcato per la promozione")) {
                isWorkProblem = true;
                specificIssuesCount++;
                advice.append("Consiglio per la gestione del ruolo:\n");
                advice.append("  - Cerca di costruire fiducia comunicando proattivamente lo stato dei tuoi task\n");
                advice.append("  - Chiedi un feedback 1-to-1 formale sulle tue prospettive di crescita\n");
                advice.append("  - Metti per iscritto gli accordi sulle deleghe e responsabilità\n\n");
            }

            // Problemi di routine (pasti, pausa)
            if (lower.contains("saltato il pranzo") || lower.contains("saltata la colazione") ||
                lower.contains("saltata la cena") || lower.contains("non ho mangiato") ||
                lower.contains("mangiato in fretta") || lower.contains("nessuna pausa") || lower.contains("senza pausa")) {
                specificIssuesCount++;
                advice.append("Consiglio per la routine:\n");
                advice.append("  - Cerca di fare pause regolari per mangiare, anche veloci\n");
                advice.append("  - Porta con te spuntini sani (frutta, yogurt, noci)\n\n");
            }

            // Problemi di studio (solo se non ci sono problemi urgenti, non abbiamo già consigli universitari, E non c'è stanchezza!)
            if (urgentIssuesCount == 0 && !isUniversityProblem &&
                !(lower.contains("stanco") || lower.contains("stanca") || lower.contains("esausto") || lower.contains("esausta") ||
                  lower.contains("non ho più energia") || lower.contains("senza energie") || lower.contains("affaticato")) &&
                (lower.contains("studio") || lower.contains("studiare") || lower.contains("esame") || lower.contains("esami") ||
                lower.contains("compiti") || lower.contains("esercizi")) &&
                !(lower.contains("passato") || lower.contains("passata") || lower.contains("vinto") || lower.contains("vinta") ||
                  lower.contains("benissimo") || lower.contains("bene"))) {
                specificIssuesCount++;
                advice.append("Consiglio per lo studio:\n");
                advice.append("  - Usa la tecnica del Pomodoro: 25 minuti di studio, 5 minuti di pausa\n");
                advice.append("  - Dividi gli argomenti in piccoli passaggi gestibili\n");
                if (isMorning) {
                    advice.append("  - La mattina è un buon momento per studiare, ma ricorda le pause\n");
                }
                advice.append("  - Se possibile, organizza un gruppo di studio con amici\n\n");
            }

            // Problemi di lavoro (solo se non ci sono problemi urgenti, non abbiamo già consigli lavorativi, E non c'è stanchezza!)
            if (urgentIssuesCount == 0 && !isWorkProblem &&
                !(lower.contains("stanco") || lower.contains("stanca") || lower.contains("esausto") || lower.contains("esausta") ||
                  lower.contains("non ho più energia") || lower.contains("senza energie") || lower.contains("affaticato")) &&
                (lower.contains("lavoro") || lower.contains("lavorare") || lower.contains("ufficio") ||
                lower.contains("scadenza") || lower.contains("scadenze") || lower.contains("riunione")) &&
                !(lower.contains("passato") || lower.contains("passata") || lower.contains("vinto") || lower.contains("vinta") ||
                  lower.contains("benissimo") || lower.contains("bene"))) {
                specificIssuesCount++;
                advice.append("Consiglio per il lavoro:\n");
                advice.append("  - Organizza le attività per priorità (es. matrice di Eisenhower)\n");
                advice.append("  - Evita il multitasking: concentrati su un compito alla volta\n");
                advice.append("  - Fai una pausa di 5-10 minuti ogni ora\n\n");
            }
            
            // Consigli generali per categoria (solo se non ci sono consigli specifici)
            if (specificIssuesCount == 0) {
                switch (category) {
                    case UNIVERSITY:
                        advice.append("Consiglio per lo studio:\n");
                        advice.append("  - Organizza lo studio in piccoli obiettivi\n");
                        advice.append("  - Usa la tecnica del Pomodoro\n\n");
                        break;

                    case WORK:
                        advice.append("Consiglio per il lavoro:\n");
                        advice.append("  - Organizza le attività per priorità\n");
                        advice.append("  - Evita il multitasking\n\n");
                        break;

                    case ANXIETY:
                        if ("ALTO".equals(level)) {
                            advice.append("Consiglio per l'ansia:\n");
                            advice.append("  - Respira lentamente per alcuni minuti\n");
                            advice.append("  - Allontanati temporaneamente dalla situazione stressante\n\n");
                        } else if ("MEDIO".equals(level)) {
                            advice.append("Consiglio per l'ansia:\n");
                            advice.append("  - Respira lentamente per alcuni minuti\n");
                            advice.append("  - Concediti una breve pausa\n\n");
                        }
                        break;

                    case ANGER:
                        advice.append("Consiglio per la rabbia:\n");
                        advice.append("  - Allontanati per qualche minuto dalla situazione\n");
                        advice.append("  - Respira lentamente prima di reagire\n\n");
                        break;

                    case FATIGUE:
                        advice.append("Consiglio per la stanchezza:\n");
                        advice.append("  - Dormi almeno 7-8 ore\n");
                        advice.append("  - Idratati regolarmente\n\n");
                        break;

                    case GENERAL_STRESS:
                        advice.append("Consiglio per lo stress:\n");
                        advice.append("  - Concediti una breve pausa\n");
                        advice.append("  - Respira lentamente per qualche minuto\n\n");
                        break;

                    case CLIMATE:
                        advice.append("Consiglio per il clima:\n");
                        advice.append("  - Adatta le tue abitudini alle condizioni meteorologiche attuali\n");
                        advice.append("  - Assicurati di essere comodo e al sicuro\n\n");
                        break;

                    case UNCERTAIN:
                        advice.append("Non ho capito bene il tuo messaggio\n");
                        advice.append("  - Prova a descrivere come ti senti usando più dettagli\n\n");
                        break;

                    default:
                        advice.append("Mantieni un buon equilibrio tra attività e riposo\n\n");
                }
            }
        }

        // Un solo consiglio temporale (solo se ci sono già consigli specifici o se è rilevante) - non per frasi positive
        boolean shouldAddTemporalAdvice = !(isPositive || (hasPositiveKeywords && score == 0 && !hasStressKeywords));
        
        if (shouldAddTemporalAdvice) {
            boolean showEveningAdvice = false;
            boolean showMorningAdvice = false;
            boolean showAfternoonAdvice = false;

            // Verifica se il testo ha parole che indicano la mattina/pomeriggio/sera
            if (lower.contains("stasera") || lower.contains("sera") || lower.contains("notte") || lower.contains("dormire") || lower.contains("dormito")) {
                showEveningAdvice = true;
            }
            if (lower.contains("mattina") || lower.contains("colazione") || lower.contains("svegliato")) {
                showMorningAdvice = true;
            }
            if (lower.contains("pomeriggio") || lower.contains("pranzo")) {
                showAfternoonAdvice = true;
            }

            // Consigli temporali solo se la frase ha parole specifiche per mattina/sera/pomeriggio
            if (specificIssuesCount > 0) {
                if (isMorning && showMorningAdvice) {
                    advice.append("Consiglio per la mattina:\n");
                    advice.append("  - Inizia la giornata con 5 minuti di respirazione o stretching\n");
                    advice.append("  - Una colazione sana darà energia per tutta la mattina\n\n");
                } else if (isAfternoon && showAfternoonAdvice) {
                    advice.append("Consiglio per il pomeriggio:\n");
                    advice.append("  - Se ti senti stanco, una passeggiata di 10 minuti può aiutare\n\n");
                } else if (isEvening && (showEveningAdvice || specificIssuesCount > 0 && (lower.contains("non ho dormito") || lower.contains("non dormito") || lower.contains("insonnia") || lower.contains("notte insonne") || lower.contains("notte bianca") || lower.contains("dormito male")))) {
                    advice.append("Consiglio per la sera:\n");
                    advice.append("  - Prepara il cervello al riposo: niente schermi per almeno 1 ora prima di dormire\n");
                    advice.append("  - Una tisana calda (camomilla, tiglio) può aiutarti a rilassarti\n\n");
                }
            }

            // Consiglio per livello di stress (SOLO SE NON CI SONO CONSIGLI SPECIFICI e siamo in ambito Studio/Lavoro)
            boolean isWorkOrStudy = (category == StressCategory.WORK || category == StressCategory.UNIVERSITY);
            if (specificIssuesCount == 0 && isWorkOrStudy) {
                if ("ALTO".equals(level)) {
                    advice.append("Livello di stress alto:\n");
                    advice.append("  - Valuta una pausa immediata di almeno 15-30 minuti\n");
                    advice.append("  - Se possibile, allontanati dalla situazione stressante\n\n");
                } else if ("MEDIO".equals(level)) {
                    advice.append("Livello di stress moderato:\n");
                    advice.append("  - Alterna attività e recupero\n");
                    advice.append("  - Fai una breve pausa di 5-10 minuti\n\n");
                }
            }
        }

        // Consigli per burnout e stress cronico (dai behaviors)
        if (behaviors != null) {
            if (behaviors.contains("BURNOUT")) {
                advice.append("Attenzione: rischio burnout rilevato!\n");
                advice.append("  - I tuoi livelli di stress sono costantemente elevati da molte analisi consecutive\n");
                advice.append("  - Ti consigliamo vivamente di prendere una pausa significativa e parlarne con un professionista\n\n");
            } else if (behaviors.contains("STRESS_CRONICO")) {
                advice.append("Attenzione: rischio stress cronico rilevato!\n");
                advice.append("  - Stress costantemente medio-alto senza adeguate fasi di recupero\n");
                advice.append("  - Cerca di inserire attività rilassanti nel quotidiano (es. passeggiate, meditazione)\n\n");
            }

            if (behaviors.contains("PEGGIORAMENTO")) {
                advice.append("Trend in aumento: stress in crescita, prenditi subito una pausa!\n\n");
            } else if (behaviors.contains("MIGLIORAMENTO")) {
                advice.append("Trend in miglioramento: grandissimo, continua così!\n\n");
            }
        }

        return advice.toString();
    }

    private String generateTrendComment(int score, String level) {

        if ("INCERTO".equals(level)) {
            return "";
        }

        if (previousScore == -1) {

            previousScore = score;
            previousLevel = level;

            return "";
        }

        StringBuilder trend = new StringBuilder();

        trend.append("\n\n");

        if (!level.equals(previousLevel)) {

            if ("ALTO".equals(level)) {

                trend.append("Il tuo livello di stress è aumentato rispetto all'ultima analisi.");

            } else if ("MEDIO".equals(level)) {

                if ("BASSO".equals(previousLevel)) {

                    trend.append("Il tuo livello di stress è aumentato rispetto all'ultima analisi.");

                } else {

                    trend.append("Il tuo livello di stress è diminuito rispetto all'ultima analisi.");

                }

            } else {

                trend.append("Il tuo livello di stress è diminuito rispetto all'ultima analisi.");

            }

        } else {

            switch (level) {

                case "ALTO":

                    if (score > previousScore) {

                        trend.append("Il livello di stress rimane elevato ed è ulteriormente aumentato.");

                    } else if (score < previousScore) {

                        trend.append("Il livello di stress rimane elevato, anche se leggermente inferiore rispetto all'ultima analisi.");

                    } else {

                        trend.append("Il livello di stress rimane elevato.");

                    }

                    break;

                case "MEDIO":

                    trend.append("Il livello di stress rimane moderato.");

                    break;

                case "BASSO":

                    trend.append("Il livello di stress rimane basso.");

                    break;
            }
        }

        previousScore = score;
        previousLevel = level;

        return trend.toString();
    }
}
