
import it.uniba.stressaware.service.StressAnalyzer;
import it.uniba.stressaware.model.AnalysisResult;
import it.uniba.stressaware.model.StressCategory;
import java.util.Arrays;
import java.util.List;

public class TestFrasi {

    public static void main(String[] args) {
        List<String> frasiProblematiche = Arrays.asList(
            "Fa troppo caldo oggi, non ce la faccio più!",
            "Ho preso un voto basso, sono deluso.",
            "Materia impossibile, non capisco niente!",
            "Tesi che non va avanti, sono bloccato.",
            "Relatore che non mi aiuta, sono frustrato.",
            "Fuori corso da anni, non so come fare.",
            "Slides non sufficienti, non so come studiare.",
            "Professore severo, ho paura!",
            "Carico di lavoro eccessivo, sono sopraffatto!",
            "Straordinari continui, sono esausto!",
            "Scadenze tutte insieme, sto per impazzire!",
            "Litigio con un collega, è stato orribile!",
            "Presentazione importante domani, sono terrorizzato!",
            "Meeting con clienti difficili, sono nervoso!",
            "Progetto bloccato, non so come continuare!",
            "Riunioni infinite tutta la giornata!",
            "Non sono stato promosso, sono deluso!",
            "Stipendio basso, non basta!",
            "Voglio lasciare il lavoro, sono stressato!"
        );

        System.out.println("=== TEST FRASE PROBLEMATICHE ===\n");

        for (String frase : frasiProblematiche) {
            System.out.println("FRASE: " + frase);
            AnalysisResult result = StressAnalyzer.analyze(frase);
            System.out.println("Score: " + result.getStressScore());
            System.out.println("Level: " + result.getStressLevel());
            System.out.println("Category: " + result.getStressCategory());
            
            String advice = generateAdvice(result.getStressScore(), result.getStressLevel().name(), 
                result.getStressCategory(), frase);
            System.out.println("CONSIGLI:\n" + advice);
            System.out.println("---");
        }
    }

    public static String generateAdvice(int score, String level, StressCategory category, String userInput) {
        StringBuilder advice = new StringBuilder();
        String lower = userInput.toLowerCase();

        // Check positive first
        boolean hasStressKeywords = lower.contains("non ho studiato") || lower.contains("non ho passato") || 
            lower.contains("bocciato") || lower.contains("voto basso") || lower.contains("non capisco") || 
            lower.contains("non mi ricordo") || lower.contains("bloccato") || lower.contains("non so come") || 
            lower.contains("non ce la faccio") || lower.contains("paura") || lower.contains("terribile") || 
            lower.contains("orribile") || lower.contains("impossibile") || lower.contains("stressante");
        boolean hasPositiveKeywords = lower.contains("bene") || lower.contains("benissimo") || 
            lower.contains("felice") || lower.contains("felicissimo") || lower.contains("contento") || 
            lower.contains("contenta") || lower.contains("vinto") || lower.contains("vinta") || 
            lower.contains("passato") || lower.contains("passata") || lower.contains("massimo") || 
            lower.contains("preferita") || lower.contains("preferito") || lower.contains("toccasana");
        boolean isPositive = (score == 0 && "BASSO".equals(level)) || category == StressCategory.POSITIVE;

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

        // ==== Problemi relazionali ====
        boolean hasUniversityContext = lower.contains("esame") || lower.contains("esami") || lower.contains("voto") ||
            lower.contains("studio") || lower.contains("università") || lower.contains("tesi") ||
            lower.contains("professore") || lower.contains("docente") || lower.contains("compagno") ||
            lower.contains("slides") || lower.contains("appunti") || lower.contains("fuori corso");
        boolean hasWorkContext = lower.contains("lavoro") || lower.contains("ufficio") || lower.contains("capo") ||
            lower.contains("collega") || lower.contains("manager") || lower.contains("direttore") ||
            lower.contains("stipendio") || lower.contains("promosso") || lower.contains("promossa") ||
            lower.contains("progetto") || lower.contains("presentazione") || lower.contains("meeting") ||
            lower.contains("riunione") || lower.contains("cliente") || lower.contains("clienti");

        boolean isWorkRelationship = hasWorkContext && (lower.contains("litigato") || lower.contains("litigio") || 
            lower.contains("litiga") || lower.contains("discussione") || lower.contains("discussioni") || 
            lower.contains("conflitto") || lower.contains("conflitti") || lower.contains("non mi capisce") || 
            lower.contains("non mi capiscono"));
        boolean isUniversityRelationship = hasUniversityContext && (lower.contains("litigato") || 
            lower.contains("litigio") || lower.contains("litiga") || lower.contains("discussione") || 
            lower.contains("discussioni") || lower.contains("conflitto") || lower.contains("conflitti") || 
            lower.contains("non mi capisce") || lower.contains("non mi capiscono"));

        if (lower.contains("litigato") || lower.contains("litigio") || lower.contains("litiga") ||
            lower.contains("discussione") || lower.contains("discussioni") || lower.contains("conflitto") || 
            lower.contains("conflitti") || (lower.contains("deluso") && !hasUniversityContext && !hasWorkContext) ||
            lower.contains("tradito") || lower.contains("abbandonato") || lower.contains("non mi capisce") || 
            lower.contains("non mi capiscono") || lower.contains("mi sento solo")) {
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

        // ==== Panico ====
        if (lower.contains("panico") || lower.contains("sto per impazzire")) {
            urgentIssuesCount++;
            specificIssuesCount++;
            advice.append("Consiglio per il panico:\n");
            advice.append("  - Cerca subito un luogo tranquillo e siediti\n");
            advice.append("  - Respira lentamente: inspira per 4 secondi, trattieni per 2, espira per 6\n");
            advice.append("  - Se la sensazione persiste, chiedi aiuto a qualcuno vicino\n\n");
        }

        // ==== Stanchezza ====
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

        // ==== Clima ====
        boolean hasClimateIssue = lower.contains("fa caldo") || lower.contains("fa freddo") || 
            lower.contains("umido") || lower.contains("afa") || lower.contains("pioggia") || 
            lower.contains("neve") || lower.contains("clima terribile") || lower.contains("clima pessimo") || 
            lower.contains("clima orribile") || lower.contains("gelo") || lower.contains("sole cocente") || 
            lower.contains("umidità");
        
        if (hasClimateIssue) {
            specificIssuesCount++;
            advice.append("Consiglio per il clima:\n");
            
            if (lower.contains("fa caldo") || lower.contains("afa") || lower.contains("sole cocente") || 
                lower.contains("caldo insopportabile")) {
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

        // ==== Problemi specifici universitari ====
        boolean isUniversityProblem = false;
        if (lower.contains("voto basso") || lower.contains("non ho passato") || lower.contains("bocciato")) {
            isUniversityProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per l'esame:\n");
            advice.append("  - Non definirti per un singolo voto, è solo un momento\n");
            advice.append("  - Analizza gli errori per capire dove hai sbagliato e come migliorare\n");
            advice.append("  - Parla con il professore per chiedere chiarimenti o consigli\n\n");
        }
        if (lower.contains("materia") && (lower.contains("difficile") || lower.contains("impossibile")) || 
            lower.contains("non capisco")) {
            isUniversityProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per la materia:\n");
            advice.append("  - Chiedi aiuto ai compagni o al professore, nessuno nasce esperto\n");
            advice.append("  - Prova a studiare con un gruppo di studio\n");
            advice.append("  - Usa risorse aggiuntive: video online, libri, appunti di altri studenti\n\n");
        }
        if (lower.contains("tesi") && lower.contains("non va avanti")) {
            isUniversityProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per la tesi:\n");
            advice.append("  - Parla subito con il tuo relatore per chiarire le difficoltà\n");
            advice.append("  - Dividi il lavoro in piccoli obiettivi invece di pensare a tutto insieme\n");
            advice.append("  - Prendi un piccolo passo ogni giorno, anche 30 minuti\n\n");
        }
        if (lower.contains("relatore") && (lower.contains("non mi aiuta") || lower.contains("non disponibile"))) {
            isUniversityProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per la tesi:\n");
            advice.append("  - Prova a contattare il relatore con un messaggio specifico e chiaro\n");
            advice.append("  - Chiedi un appuntamento per discutere i tuoi dubbi\n");
            advice.append("  - Se possibile, chiedi aiuto anche a un altro professore o tutor\n\n");
        }
        if (lower.contains("fuori corso")) {
            isUniversityProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per l'università:\n");
            advice.append("  - Parla con un tutor o con l'ufficio orientamento per organizzare un piano\n");
            advice.append("  - Concentrati su pochi esami per volta invece di accumularne troppi\n");
            advice.append("  - Ricorda che molti studenti sono fuori corso, non è una vergogna\n\n");
        }
        if ((lower.contains("slides") || lower.contains("appunti")) && 
            (lower.contains("non sufficienti") || lower.contains("mancanti") || lower.contains("non so come studiare"))) {
            isUniversityProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per lo studio:\n");
            advice.append("  - Chiedi agli amici/compagni di condividere i loro appunti\n");
            advice.append("  - Chiedi al professore se ci sono materiali aggiuntivi o libri consigliati\n");
            advice.append("  - Prova a cercare video online che spiegano gli argomenti che non capisci\n\n");
        }
        if (lower.contains("professore") && (lower.contains("severo") || lower.contains("paura"))) {
            isUniversityProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per il professore:\n");
            advice.append("  - Ricorda che il professore è lì per insegnarti, non per spaventarti\n");
            advice.append("  - Prova a fare una domanda o chiedere un chiarimento, spesso è meno severo di quanto sembra\n");
            advice.append("  - Parla con i tuoi compagni, probabilmente hanno le stesse tue sensazioni\n\n");
        }

        // ==== Problemi specifici lavorativi ====
        boolean isWorkProblem = false;
        if (lower.contains("carico di lavoro") && (lower.contains("eccessivo") || lower.contains("troppo"))) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per il lavoro:\n");
            advice.append("  - Parla con il tuo capo per spiegare che hai troppe cose da fare\n");
            advice.append("  - Priorizza i compiti più urgenti e importanti\n");
            advice.append("  - Non esitare a chiedere aiuto ai colleghi se puoi\n\n");
        }
        if (lower.contains("scadenza") || lower.contains("scadenze")) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per le scadenze:\n");
            advice.append("  - Concentrati su quello che è strettamente necessario per le scadenze più vicine\n");
            advice.append("  - Chiedi al capo se è possibile posticipare alcune cose se davvero non ce la fai\n");
            advice.append("  - Suddividi il lavoro in piccoli passaggi per non sentirti sopraffatto\n\n");
        }
        if (lower.contains("straordinari") && lower.contains("continui")) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per gli straordinari:\n");
            advice.append("  - Parla con il capo per capire se questa situazione è temporanea o permanente\n");
            advice.append("  - Ricorda che il riposo è fondamentale per la tua produttività a lungo termine\n");
            advice.append("  - Se la situazione è insostenibile, valuta alternative\n\n");
        }
        if (lower.contains("progetto") && (lower.contains("bloccato") || lower.contains("non so come continuare"))) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per il progetto:\n");
            advice.append("  - Parla con il tuo capo o con i colleghi per chiedere aiuto o chiarimenti\n");
            advice.append("  - Fai una lista dei passaggi che ti bloccano per affrontarli uno alla volta\n");
            advice.append("  - A volte prendersi una pausa aiuta a vedere le cose da un'altra prospettiva\n\n");
        }
        if (lower.contains("presentazione") && lower.contains("importante")) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per la presentazione:\n");
            advice.append("  - Prepara bene i tuoi punti chiave, più sai più ti sentirai sicuro\n");
            advice.append("  - Prova a fare una prova generale davanti a uno specchio o a un amico\n");
            advice.append("  - Ricorda che è normale essere nervosi, spesso è un segno che vuoi fare bene\n\n");
        }
        if ((lower.contains("meeting") || lower.contains("riunione")) && 
            (lower.contains("clienti") || lower.contains("cliente")) && lower.contains("difficili")) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per i clienti difficili:\n");
            advice.append("  - Prepara bene i punti da discutere prima della riunione\n");
            advice.append("  - Rimani calmo e professionale, anche se l'altra persona si agita\n");
            advice.append("  - Prendi appunti per ricordarti i dettagli importanti\n\n");
        }
        if (lower.contains("riunioni") && lower.contains("infinite")) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per le riunioni:\n");
            advice.append("  - Chiedi al tuo capo se è possibile partecipare solo alle riunioni che ti riguardano direttamente\n");
            advice.append("  - Proponi di limitare la durata delle riunioni o di usare email per alcuni aggiornamenti\n\n");
        }
        if (lower.contains("capo") && (lower.contains("severo") || lower.contains("non capisce") || lower.contains("urla"))) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per il capo:\n");
            advice.append("  - Cerca di comunicare in modo chiaro e calmo\n");
            advice.append("  - Se la situazione è insostenibile, parla con il dipartimento HR\n");
            advice.append("  - Ricorda che il tuo benessere è più importante di un lavoro\n\n");
        }
        if (lower.contains("ambiente di lavoro") && lower.contains("tossico")) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per l'ambiente di lavoro:\n");
            advice.append("  - Parla con qualcuno di cui ti fidi (collega, amico, famiglia)\n");
            advice.append("  - Inizia a cercare alternative se la situazione non migliora\n");
            advice.append("  - Non ti senti obbligato a sopportare un ambiente tossico\n\n");
        }
        if (lower.contains("non sono stato promosso") || lower.contains("non sono stata promossa") || 
            lower.contains("non sono promosso")) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per la promozione:\n");
            advice.append("  - Parla con il capo per capire i motivi e cosa puoi migliorare per la prossima volta\n");
            advice.append("  - Non definirti per una sola opportunità, ce ne saranno altre\n");
            advice.append("  - Usa questa esperienza per crescere professionalmente\n\n");
        }
        if (lower.contains("stipendio") && lower.contains("basso")) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per il stipendio:\n");
            advice.append("  - Se pensi che il tuo stipendio non sia adeguato, prepara un elenco dei tuoi risultati per chiedere un aumento\n");
            advice.append("  - Valuta anche opportunità di lavoro alternative\n\n");
        }
        if (lower.contains("voglio lasciare il lavoro") || lower.contains("voglio mollare il lavoro")) {
            isWorkProblem = true;
            specificIssuesCount++;
            advice.append("Consiglio per il lavoro:\n");
            advice.append("  - Prendi tempo per valutare bene le tue opzioni, non prendere decisioni affrettate per lo stress\n");
            advice.append("  - Parla con qualcuno di cui ti fidi per avere un parere esterno\n");
            advice.append("  - Se decidi di cambiare, inizia a cercare alternative in modo organizzato\n\n");
        }

        // ==== Problemi di routine ====
        if (lower.contains("saltato il pranzo") || lower.contains("saltata la colazione") ||
            lower.contains("saltata la cena") || lower.contains("non ho mangiato") ||
            lower.contains("mangiato in fretta") || lower.contains("nessuna pausa") || lower.contains("senza pausa")) {
            specificIssuesCount++;
            advice.append("Consiglio per la routine:\n");
            advice.append("  - Cerca di fare pause regolari per mangiare, anche veloci\n");
            advice.append("  - Porta con te spuntini sani (frutta, yogurt, noci)\n\n");
        }

        // ==== Consigli generici studio/lavoro (solo se non ci sono già consigli specifici) ====
        if (urgentIssuesCount == 0 && !isUniversityProblem &&
            (lower.contains("studio") || lower.contains("studiare") || lower.contains("esame") || 
             lower.contains("esami") || lower.contains("compiti") || lower.contains("esercizi")) &&
            !(lower.contains("passato") || lower.contains("passata") || lower.contains("vinto") || 
              lower.contains("vinta") || lower.contains("benissimo") || lower.contains("bene"))) {
            specificIssuesCount++;
            advice.append("Consiglio per lo studio:\n");
            advice.append("  - Usa la tecnica del Pomodoro: 25 minuti di studio, 5 minuti di pausa\n");
            advice.append("  - Dividi gli argomenti in piccoli passaggi gestibili\n");
            advice.append("  - Se possibile, organizza un gruppo di studio con amici\n\n");
        }
        if (urgentIssuesCount == 0 && !isWorkProblem &&
            (lower.contains("lavoro") || lower.contains("lavorare") || lower.contains("ufficio") ||
             lower.contains("scadenza") || lower.contains("scadenze") || lower.contains("riunione")) &&
            !(lower.contains("passato") || lower.contains("passata") || lower.contains("vinto") || 
              lower.contains("vinta") || lower.contains("benissimo") || lower.contains("bene"))) {
            specificIssuesCount++;
            advice.append("Consiglio per il lavoro:\n");
            advice.append("  - Organizza le attività per priorità (es. matrice di Eisenhower)\n");
            advice.append("  - Evita il multitasking: concentrati su un compito alla volta\n");
            advice.append("  - Fai una pausa di 5-10 minuti ogni ora\n\n");
        }

        // ==== Consigli generici per categoria (solo se nessun consiglio specifico) ====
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

        return advice.toString();
    }
}
