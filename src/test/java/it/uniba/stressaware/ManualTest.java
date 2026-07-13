package it.uniba.stressaware;

import it.uniba.stressaware.model.AnalysisResult;
import it.uniba.stressaware.model.StressCategory;
import it.uniba.stressaware.service.StressAnalyzer;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

public class ManualTest {

    public static String generateAdvice(int score,
                                      String level,
                                      StressCategory category,
                                      String text,
                                      List<String> behaviors) {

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
                lower.contains("non ce la posso fare") || lower.contains("mi arrendo") ||
                lower.contains("schifo") || lower.contains("colpa") || lower.contains("concluso nulla")) {
                urgentIssuesCount++;
                specificIssuesCount++;
                advice.append("Consiglio emotivo:\n");
                advice.append("  - È normale sentirsi così a volte, non definirti per un singolo episodio\n");
                advice.append("  - Prova a parlare di come ti senti con qualcuno di cui ti fidi\n");
                if (lower.contains("colpa") || lower.contains("schifo")) {
                    advice.append("  - Il senso di colpa o l'insoddisfazione sono segnali che qualcosa non va, ma non ti definiscono\n");
                    advice.append("  - Cerca di essere meno severo con te stesso e ricomincia da un piccolo passo positivo\n");
                } else {
                    advice.append("  - Se vuoi, puoi iniziare con piccoli passaggi invece di pensare a tutto subito\n");
                }
                advice.append("\n");
            }

            // Problemi digitali / dipendenza (telefono, social)
            if (lower.contains("telefono") || lower.contains("social") || lower.contains("staccarmi")) {
                specificIssuesCount++;
                advice.append("Consiglio per il benessere digitale:\n");
                advice.append("  - Prova a impostare dei timer di utilizzo per le app che ti distraggono di più\n");
                advice.append("  - Metti il telefono in un'altra stanza quando hai bisogno di concentrarti o riposare\n");
                advice.append("  - Sostituisci il tempo online con un'attività manuale o una breve passeggiata\n\n");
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

    public static void main(String[] args) {
        List<String> testPhrases = Arrays.asList(
                // Positive phrases
                "Oggi è la mia giornata preferita!",
                "Ho vinto al concorso, sono felicissimo!",
                "Ho passato l'esame con il massimo dei voti!",
                "Stasera cena con gli amici, sono contento!",
                "Ho fatto una lunga corsa e mi sono sentito benissimo.",
                // Climate phrases (new!)
                "Fa troppo caldo oggi, non ce la faccio più!",
                "Afa insopportabile, mi sento male.",
                "Fa freddo e umido, non mi sento bene.",
                "Gelo terribile oggi, non posso uscire!",
                "Pioggia che non finisce, è terribile!",
                "Neve abbondante, devo stare a casa.",
                "Clima perfetto oggi, sono felicissimo!",
                "Giornata soleggiata e bella.",
                // University phrases (new!)
                "Ho un esame domani e non ho studiato niente!",
                "Sessione d'esami terribile, sono stressato!",
                "Non ho passato l'esame, devo rifarlo.",
                "Ho preso un voto basso, sono deluso.",
                "Prova intermedia domani, sono nervoso.",
                "Materia impossibile, non capisco niente!",
                "Progetto di gruppo stressante, devo fare tutto io!",
                "Tesi che non va avanti, sono bloccato.",
                "Relatore che non mi aiuta, sono frustrato.",
                "Fuori corso da anni, non so come fare.",
                "Studio giorno e notte, sono esausto!",
                "Troppi compiti, non ho tempo per niente!",
                "Esame orale che mi terrorizza!",
                "Slides non sufficienti, non so come studiare.",
                "Professore severo, ho paura!",
                // Work phrases (new!)
                "Lavoro stressante, non ce la faccio più!",
                "Carico di lavoro eccessivo, sono sopraffatto!",
                "Straordinari continui, sono esausto!",
                "Scadenza domani, non ho finito il progetto!",
                "Scadenze tutte insieme, sto per impazzire!",
                "Capo severo che mi urla contro!",
                "Litigio con un collega, è stato orribile!",
                "Ambiente di lavoro tossico, non so come fare!",
                "Presentazione importante domani, sono terrorizzato!",
                "Meeting con clienti difficili, sono nervoso!",
                "Progetto bloccato, non so come continuare!",
                "Riunioni infinite tutta la giornata!",
                "Non sono stato promosso, sono deluso!",
                "Stipendio basso, non basta!",
                "Voglio lasciare il lavoro, sono stressato!",
                // Negative phrases
                "Oggi ho avuto una giornata terribile, non so come farcela.",
                "Ho litigato con il mio migliore amico, è stato orribile.",
                "La mia famiglia non mi capisce, mi sento solo.",
                "Ho avuto un conflitto con la mia compagna, mi ha deluso.",
                "Mi sento abbandonato da tutti, è terribile.",
                "Ho perso il treno e adesso sono in ritardo per l'esame!",
                "Coda infinita in autostrada, sto per impazzire!",
                "Oggi studio da 7 ore, non ho più energia per continuare.",
                "Ho lavorato 12 ore consecutive, sono esausto.",
                "Il capocommenda mi ha caricato di troppe responsabilità!",
                // Mixed/uncertain
                "Oggi è andato bene, ma domani ho un esame importante.",
                "Ho finito tutti i compiti in anticipo, ma sono stanco.",
                // Complex mixed phrases
                "Ho perso il treno, sono in ritardo per l'esame e sono molto frustrato!",
                "Ho litigato con la mia compagna e adesso devo studiare per l'esame, sono esausto!",
                "Non ho dormito bene, sono stanco e ho perso l'autobus per il lavoro.",
                "Mi sento solo e oggi ho avuto una riunione terribile al lavoro.",
                "Ho studiato per 6 ore, sono stanco e ho avuto un conflitto con il mio amico.",
                "Sono in panico perché ho perso il portafoglio e sono in ritardo per la riunione!",
                // New custom test phrases
                "Ho passato tutto il weekend a dormire, mi sento uno schifo per non aver concluso nulla.",
                "Finalmente ho capito questo argomento di matematica, non mi sembra vero!",
                "Domani parto per le vacanze, ma ho l'ansia di aver dimenticato qualcosa di importante.",
                "Non riesco a staccarmi dal telefono, passo le ore sui social e mi sento in colpa.",
                "Oggi ho mangiato malissimo e ho saltato la palestra, mi sento un fallito.",
                "Ho perso i dati del computer, il backup non funziona, sto per impazzire!",
                // Complex university phrases
                "Il professore non ha spiegato bene gli argomenti e all'esame mi ha chiesto cose fuori programma, sono disperato.",
                "Continuo a studiare giorno e notte ma i miei voti non migliorano, credo che lascerò l'università.",
                "Il relatore non risponde alle mie email da settimane e la scadenza per la consegna della tesi si avvicina.",
                // Complex work phrases
                "Il mio capo continua ad aggiungermi task urgenti all'ultimo minuto e io devo sempre fare gli straordinari.",
                "Non so come gestire il rapporto con i miei colleghi, non collaborano e mi lasciano sempre il lavoro più pesante.",
                "Ho paura di non superare il periodo di prova, il carico di lavoro è insopportabile e nessuno mi affianca.",
                // Ulteriori test su Università
                "Sono in ritardo con la consegna della tesi e il mio relatore non è disponibile, sto per impazzire.",
                "Non riesco a studiare per l'esame, la materia è troppo difficile e gli appunti sono mancanti.",
                "Ho fallito l'esame per la terza volta, il professore è troppo severo e mi arrendo.",
                "Sono fuori corso da tre anni e i miei voti non migliorano, voglio abbandonare l'università.",
                // Ulteriori test sul Lavoro
                "Ambiente di lavoro estremamente tossico, i colleghi non collaborano e il mio stipendio è troppo basso.",
                "Straordinari continui ogni sera, non ce la faccio più, voglio mollare il lavoro.",
                "Ho un meeting importante domani con clienti difficili e il mio progetto è bloccato.",
                "Mi hanno aggiunto troppe responsabilità all'ultimo minuto, il carico di lavoro è insopportabile.",
                // --- 50 NUOVE FRASI DI STRESS TEST ---
                // Università: Esami e Professori
                "Ho l'orale di diritto privato domani e il professore boccia tutti, sono in panico assoluto.",
                "Non riesco a memorizzare queste diapositive, la materia è incomprensibile e mi sento un incapace.",
                "Terzo tentativo per questo esame e ho preso di nuovo un voto basso, la mia autostima è a zero.",
                "Il docente ha spiegato malissimo e pretende che sappiamo a memoria tutto il libro, è ingiusto.",
                "Non ho passato lo scritto per mezzo punto, la delusione è indescrivibile.",
                "Sessione estiva terribile: 4 esami in due settimane, sto studiando 15 ore al giorno e sono esausto.",
                "Ho fatto scena muta all'esame, il professore mi ha umiliato davanti a tutti i miei colleghi.",
                "Questo esame è un incubo, gli appunti non hanno senso e non so da dove iniziare a studiare.",
                "Sono terrorizzato dall'idea di dover rifare questo corso l'anno prossimo.",
                "Mi sento paralizzato dall'ansia da prestazione ogni volta che mi siedo davanti alla commissione d'esame.",
                // Università: Tesi, Laurea e Abbandono
                "Il relatore mi ha bocciato il primo capitolo dopo mesi di lavoro, voglio solo piangere.",
                "Nessuno mi risponde in segreteria e rischio di non potermi iscrivere all'appello di laurea.",
                "Vedo tutti i miei amici laurearsi e io sono rimasto bloccato, mi sento un fallimento totale.",
                "Ho perso ogni motivazione, studiare è diventato una tortura e credo che lascerò l'università per sempre.",
                "La scadenza per la consegna della tesi è dopodomani e il software mi ha appena cancellato metà del lavoro!",
                "Sono fuori corso da talmente tanto tempo che provo vergogna a incontrare i miei ex compagni di studio.",
                "Il professore non si è presentato al ricevimento e non mi ha nemmeno avvisato, ho perso un'intera giornata.",
                "Non riesco a trovare materiale bibliografico e il mio tutor è completamente sparito nel nulla.",
                "Vorrei mollare tutto, i voti non migliorano nonostante io non abbia più una vita sociale.",
                "L'idea della discussione della tesi mi provoca veri e propri attacchi di panico.",
                // Lavoro: Carico, Scadenze e Straordinari
                "Il cliente ha cambiato le specifiche del progetto ieri sera e la scadenza è stamattina, sto impazzendo.",
                "Lavoro 10 ore al giorno e non è mai abbastanza, il carico di lavoro è semplicemente disumano.",
                "Il server di produzione è andato giù, il capo urla e nessuno sa come risolvere il problema.",
                "Mi costringono a fare straordinari non pagati, mi sento sfruttato e completamente esaurito.",
                "Ho troppe responsabilità e zero potere decisionale, è la ricetta perfetta per l'esaurimento nervoso.",
                "Oggi ho dovuto coprire il turno di due colleghi malati, non ho mangiato e mi tremano le mani dallo stress.",
                "Il progetto è in ritardo di mesi, i fondi sono finiti e io non dormo la notte per l'ansia.",
                "Continuano ad aggiungermi task urgenti all'ultimo minuto come se io non avessi una vita privata.",
                "Sono rientrato dalle ferie e ho trovato 400 email non lette, voglio licenziarmi all'istante.",
                "La scadenza del bando è tra un'ora e il portale governativo è bloccato, potremmo perdere milioni.",
                // Lavoro: Relazioni, Capo e Ambiente Tossico
                "Il mio manager mi micromanaggia costantemente, non ho un minimo di autonomia e sono frustrato.",
                "L'ambiente di lavoro è un covo di vipere, i colleghi parlano alle spalle e non collaborano mai.",
                "Sono stato scavalcato per la promozione da uno che lavora metà di me, la rabbia è incontenibile.",
                "Il periodo di prova sta finendo e il mio supervisore non mi ha fatto mezzo complimento, ho il terrore di essere licenziato.",
                "Ho sollevato un problema di sicurezza e mi hanno isolato, mi sento completamente solo in ufficio.",
                "Il capo ha preso il merito del mio lavoro davanti al direttore generale, sono disgustato.",
                "Ho dovuto gestire un cliente maleducato e aggressivo per ore senza alcun supporto aziendale.",
                "Mi hanno negato le ferie per la terza volta di fila a causa di 'emergenze aziendali'.",
                "Non vengo pagato abbastanza per sopportare questo clima di terrore psicologico quotidiano.",
                "Ho pianto in bagno per la frustrazione dopo l'ennesima riunione in cui mi hanno trattato a pesci in faccia.",
                // Misti: Clima, Trasporti, Vita ed Esaurimento Cronico
                "Treno cancellato per colpa della neve, ho perso la coincidenza e adesso salterò un colloquio di lavoro vitale.",
                "C'è un'afa asfissiante in ufficio perché l'aria condizionata è rotta, mi sento svenire dalla stanchezza.",
                "Non dormo da due giorni per preparare la presentazione e stamattina ho pure forato una gomma dell'auto.",
                "Ho fatto le tre di notte sui libri, stamattina fa un freddo cane e l'autobus mi ha lasciato a piedi.",
                "Sono in ritardo per l'esame, c'è un traffico infernale e la mia ansia ha raggiunto livelli insostenibili.",
                "Ho litigato furiosamente con il mio partner perché il lavoro mi sta assorbendo ogni energia vitale.",
                "Il mio computer si è rotto perdendo gli appunti, piove a dirotto e non ho i soldi per comprarne uno nuovo.",
                "Sopravvivo a caffè e ansia, non ho più il controllo della mia vita tra università e lavoretti serali.",
                "Mio padre sta male, io ho la febbre ma devo comunque finire questa maledetta relazione tecnica per domani.",
                "Sono così stanco che ieri mi sono addormentato in metro e ho saltato la fermata per arrivare in dipartimento.",
                // --- NUOVE FRASI COMPLESSE PER TUTTE LE CATEGORIE ---
                // ANXIETY (Ansia / Panico non legato a università o lavoro)
                "Ho un senso di angoscia costante nel petto e non riesco a respirare bene, ho troppa paura del futuro.",
                "Mi sento agitato senza motivo da tre giorni, è come se dovesse succedere qualcosa di terribile da un momento all'altro.",
                // ANGER (Rabbia, Conflitti interpersonali)
                "Ho litigato furiosamente con il mio padrone di casa e l'odio che provo in questo momento è indescrivibile.",
                "Sono arrabbiato nero perché mi hanno rubato la bicicletta e la polizia non fa nulla, è una vergogna!",
                // FATIGUE (Stanchezza cronica, Sonno, Spossatezza)
                "Non ho chiuso occhio per tutta la notte, mi sento uno straccio e sono fisicamente distrutto.",
                "La spossatezza mi sta uccidendo, non ho le forze nemmeno per alzarmi dal letto a prepararmi un caffè.",
                // GENERAL_STRESS / GENERIC (Problemi di vita, Trasporti, Imprevisti)
                "Ho perso le chiavi di casa, il telefono è scarico e mi sento completamente abbandonato dal mondo.",
                "La mia vita è un disastro, mi sento sopraffatto da tutto e non so come farcela ad andare avanti.",
                // CLIMATE (Meteo estremo con impatto emotivo)
                "Questa pioggia ininterrotta mi mette una tristezza infinita, il freddo mi entra nelle ossa e non voglio uscire.",
                "L'afa di oggi è insopportabile, mi sento debole e sudato, il clima è letteralmente un inferno.",
                // POSITIVE (Successo, Gioia, Euforia)
                "Ho ricevuto una notizia bellissima, la mia giornata preferita in assoluto, mi sento invincibile!",
                "Ho finalmente concluso quel progetto personale e mi sento benissimo, un momento perfetto.",
                // UNCERTAIN (Frasi ambigue o senza indicatori)
                "Oggi ho comprato il pane e poi sono tornato a casa guardando la televisione sul divano.",
                "La scatola è sulla scrivania vicino alla finestra del salotto."
        );

        try {
            java.io.PrintWriter writer = new java.io.PrintWriter("test_output.txt", "UTF-8");
            writer.println("=== MANUAL TEST ===");
            System.out.println("=== MANUAL TEST ===");
            for (String phrase : testPhrases) {
                writer.println("\n--- Phrase: \"" + phrase + "\" ---");
                System.out.println("\n--- Phrase: \"" + phrase + "\" ---");
                AnalysisResult result = StressAnalyzer.analyze(phrase);
                writer.println("Score: " + result.getStressScore());
                System.out.println("Score: " + result.getStressScore());
                writer.println("Level: " + result.getStressLevel());
                System.out.println("Level: " + result.getStressLevel());
                writer.println("Category: " + result.getStressCategory());
                System.out.println("Category: " + result.getStressCategory());
                writer.println("Indicators: " + result.getLinguisticIndicators());
                System.out.println("Indicators: " + result.getLinguisticIndicators());
                writer.println("\n--- Recommendations ---");
                System.out.println("\n--- Recommendations ---");
                String recommendations = generateAdvice(
                    result.getStressScore(),
                    result.getStressLevel().name(),
                    result.getStressCategory(),
                    phrase,
                    null
                );
                writer.println(recommendations);
                System.out.println(recommendations);

                // Save result to history file
                it.uniba.stressaware.service.CsvManager.saveRecord(
                    result.getStressScore(),
                    result.getStressLevel().name(),
                    result.getStressCategory() != null ? result.getStressCategory().name() : "GENERIC",
                    phrase,
                    recommendations
                );
            }
            writer.close();
            System.out.println("\nTest output saved to test_output.txt");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
