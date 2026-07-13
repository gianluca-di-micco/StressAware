
package it.uniba.stressaware;

import it.uniba.stressaware.service.StressAnalyzer;
import it.uniba.stressaware.model.AnalysisResult;
import it.uniba.stressaware.model.StressCategory;

import java.util.Arrays;
import java.util.List;

public class TestTutti {
    public static String generateAdvice(int score, String level, StressCategory category, String userInput, List<String> behaviors) {
        StringBuilder advice = new StringBuilder();
        String lower = userInput.toLowerCase();
        boolean isMorning = true; // Default per semplificare i test
        boolean isAfternoon = false;
        boolean isEvening = false;

        // Verifica se è una frase positiva (score 0 e livello BASSO o POSITIVE)
        boolean isPositive = (score == 0 && "BASSO".equals(level)) || category == StressCategory.POSITIVE;
        // Controlla se la frase ha parole che indicano stress (anche se score è 0)
        boolean hasStressKeywords = lower.contains("non ho studiato") || lower.contains("non ho passato") || lower.contains("bocciato") || lower.contains("voto basso") || lower.contains("non capisco") || lower.contains("non mi ricordo") || lower.contains("bloccato") || lower.contains("non so come") || lower.contains("non ce la faccio") || lower.contains("paura") || lower.contains("terribile") || lower.contains("orribile") || lower.contains("impossibile") || lower.contains("stressante");
        // Escludi le frasi positive che contengono parole positive, ma non se ci sono parole di stress
        boolean hasPositiveKeywords = lower.contains("bene") || lower.contains("benissimo") || lower.contains("felice") || lower.contains("felicissimo") || lower.contains("contento") || lower.contains("contenta") || lower.contains("vinto") || lower.contains("vinta") || lower.contains("passato") || lower.contains("passata") || lower.contains("massimo") || lower.contains("preferita") || lower.contains("preferito") || lower.contains("toccasana");

        if (isPositive || (hasPositiveKeywords && score == 0 && !hasStressKeywords)) {
            advice.append("Sono felice per te!\n");
            if (lower.contains("passato") || lower.contains("passata")) {
                advice.append("  - Congratulazioni per aver superato l'esame!\n");
            } else if (lower.contains("vinto") || lower.contains("vinta")) {
                advice.append("  - Hai vinto qualcosa, è fantastico!\n");
            }
            return advice.toString();
        }

        int specificIssuesCount = 0;
        int urgentIssuesCount = 0;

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

        boolean isWorkRelationship = hasWorkContext && (lower.contains("litigato") || lower.contains("litigio") || lower.contains("litiga") ||
                lower.contains("discussione") || lower.contains("discussioni") ||
                lower.contains("conflitto") || lower.contains("conflitti") ||
                lower.contains("non mi capisce") || lower.contains("non mi capiscono"));
        boolean isUniversityRelationship = hasUniversityContext && (lower.contains("litigato") || lower.contains("litigio") || lower.contains("litiga") ||
                lower.contains("discussione") || lower.contains("discussioni") ||
                lower.contains("conflitto") || lower.contains("conflitti") ||
                lower.contains("non mi capisce") || lower.contains("non mi capiscono"));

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
                advice.append("  - Se la situazione è grave, puoi chiedere aiuto al tuo capo o al dipartimento HR\n\n");
            } else if (isUniversityRelationship) {
                advice.append("Consiglio per relazioni universitarie:\n");
                advice.append("  - Prendi del tempo per calmarti prima di parlare\n");
                advice.append("  - Cerca di comunicare in modo chiaro e rispettoso\n");
                advice.append("  - Se hai problemi con un professore, puoi chiedere aiuto a un tutor o al dipartimento\n\n");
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
                advice.append("\n");
            }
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

        // Stanchezza
        if (lower.contains("stanco") || lower.contains("esausto") || lower.contains("affaticato")) {
            urgentIssuesCount++;
            specificIssuesCount++;
            advice.append("Consiglio per la stanchezza:\n");
            advice.append("  - Dormi almeno 7-8 ore\n");
            advice.append("  - Idratati regolarmente\n");
            if (lower.contains("esausto")) {
                advice.append("  - Prendi una pausa significativa per riposarti\n");
            }
            advice.append("\n");
        }

        // Clima
        boolean hasClimateIssue = lower.contains("fa caldo") || lower.contains("fa freddo") || lower.contains("umido") || lower.contains("afa") || lower.contains("pioggia") || lower.contains("neve") || lower.contains("clima terribile") || lower.contains("clima pessimo") || lower.contains("clima orribile") || lower.contains("gelo") || lower.contains("sole cocente") || lower.contains("umidità");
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
        // Relatore non disponibile
        if (lower.contains("relatore") && (lower.contains("non mi aiuta") || lower.contains("non disponibile"))) {
            isUniversityProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per la tesi:\n");
            advice.append("  - Prova a contattare il relatore con un messaggio specifico e chiaro\n");
            advice.append("  - Chiedi un appuntamento per discutere i tuoi dubbi\n");
            advice.append("  - Se possibile, chiedi aiuto anche a un altro professore o tutor\n\n");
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
        // Slides/appunti insufficienti
        if ((lower.contains("slides") || lower.contains("appunti")) && (lower.contains("non sufficienti") || lower.contains("mancanti") || lower.contains("non so come studiare"))) {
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
        // Carico di lavoro eccessivo
        if (lower.contains("carico di lavoro") && (lower.contains("eccessivo") || lower.contains("troppo"))) {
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
            advice.append("Consiglio per il stipendio:\n");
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

        // Problemi di studio (solo se non ci sono problemi urgenti e non abbiamo già consigli universitari!)
        if (urgentIssuesCount == 0 && !isUniversityProblem &&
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

        // Problemi di lavoro (solo se non ci sono problemi urgenti e non abbiamo già consigli lavorativi!)
        if (urgentIssuesCount == 0 && !isWorkProblem &&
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
                // Climate phrases
                "Fa troppo caldo oggi, non ce la faccio più!",
                "Afa insopportabile, mi sento male.",
                "Fa freddo e umido, non mi sento bene.",
                "Gelo terribile oggi, non posso uscire!",
                "Pioggia che non finisce, è terribile!",
                "Neve abbondante, devo stare a casa.",
                "Clima perfetto oggi, sono felicissimo!",
                "Giornata soleggiata e bella.",
                // University phrases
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
                // Work phrases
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
                "Sono in panico perché ho perso il portafoglio e sono in ritardo per la riunione!"
        );

        System.out.println("=== TEST TUTTE LE FRASI ===");
        for (String phrase : testPhrases) {
            System.out.println("\n========================================");
            System.out.println("Frase: \"" + phrase + "\"");
            System.out.println("========================================");

            AnalysisResult result = StressAnalyzer.analyze(phrase);
            System.out.println("Score di stress: " + result.getStressScore());
            System.out.println("Livello di stress: " + result.getStressLevel());
            System.out.println("Categoria: " + result.getStressCategory());
            System.out.println("Indicatori: " + result.getLinguisticIndicators());

            System.out.println("\n--- CONSIGLI ---");
            String recommendations = generateAdvice(
                    result.getStressScore(),
                    result.getStressLevel().name(),
                    result.getStressCategory(),
                    phrase,
                    null
            );
            System.out.println(recommendations);
        }
    }
}
