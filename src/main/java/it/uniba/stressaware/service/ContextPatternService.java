package it.uniba.stressaware.service;

import it.uniba.stressaware.model.PatternAnalysisResult;
import java.util.LinkedHashMap;
import java.util.Map;

public class ContextPatternService {

    private static final Map<String, Integer> PATTERNS = new LinkedHashMap<>();

    static {

        // ===== Malessere Fisico =====
        PATTERNS.put("sto male", 3);
        PATTERNS.put("mi sento male", 3);
        PATTERNS.put("mi sento malissimo", 5);
        PATTERNS.put("sto malissimo", 5);
        PATTERNS.put("mal di testa", 2);
        PATTERNS.put("mal di stomaco", 2);
        PATTERNS.put("mi fa male la testa", 2);
        PATTERNS.put("mi fa male lo stomaco", 2);
        PATTERNS.put("stomaco chiuso", 2);
        PATTERNS.put("non riesco a mangiare", 2);
        PATTERNS.put("non ho appetito", 2);
        PATTERNS.put("ho mal di testa", 2);
        PATTERNS.put("tensione muscolare", 2);
        PATTERNS.put("mi tremano le mani", 3);

        // ===== Narrazioni Quotidiane Negative =====
        PATTERNS.put("giornata pesante", 3);
        PATTERNS.put("giornata terribile", 4);
        PATTERNS.put("giornata di merda", 5);
        PATTERNS.put("brutta giornata", 3);
        PATTERNS.put("una giornata da dimenticare", 4);
        PATTERNS.put("tutto è andato male", 4);
        PATTERNS.put("tutto storto", 3);
        PATTERNS.put("tutto sta andando male", 4);
        PATTERNS.put("è andata male", 3);
        PATTERNS.put("non ne posso più", 4);
        PATTERNS.put("ho avuto un casino", 3);
        PATTERNS.put("sono a pezzi", 4);
        PATTERNS.put("sono distrutto", 4);
        PATTERNS.put("sono distrutta", 4);
        PATTERNS.put("non riesco a stare bene", 3);
        PATTERNS.put("mi sono svegliato male", 2);
        PATTERNS.put("mi sono svegliata male", 2);
        PATTERNS.put("oggi è andata male", 3);
        PATTERNS.put("questa settimana è stata durissima", 4);
        PATTERNS.put("periodo difficile", 3);
        PATTERNS.put("sto attraversando un momento difficile", 4);
        PATTERNS.put("momento difficile", 3);
        PATTERNS.put("non so più cosa fare", 4);
        PATTERNS.put("non so come uscirne", 4);

        // ===== Stress Relazionale =====
        PATTERNS.put("ho litigato", 3);
        PATTERNS.put("ho avuto una discussione", 3);
        PATTERNS.put("discussione accesa", 3);
        PATTERNS.put("problemi con", 2);
        PATTERNS.put("mi ha fatto arrabbiare", 3);
        PATTERNS.put("mi ha deluso", 3);
        PATTERNS.put("mi ha delusa", 3);
        PATTERNS.put("situazione difficile", 3);
        PATTERNS.put("rapporto difficile", 2);
        PATTERNS.put("conflitto con", 2);

        // ===== Stress =====
        PATTERNS.put("non ce la faccio", 4);
        PATTERNS.put("sono sotto pressione", 3);
        PATTERNS.put("mi sento sotto pressione", 3);
        PATTERNS.put("troppo lavoro", 3);
        PATTERNS.put("non riesco a rilassarmi", 3);
        PATTERNS.put("situazione insostenibile", 4);
        PATTERNS.put("mi sento scoppiare", 4);
        PATTERNS.put("voglio mollare tutto", 5);

        // ===== Ansia =====
        PATTERNS.put("non riesco a dormire", 4);
        PATTERNS.put("ho paura", 3);
        PATTERNS.put("sono in ansia", 4);
        PATTERNS.put("mi sento agitato", 3);
        PATTERNS.put("mi sento agitata", 3);
        PATTERNS.put("attacco di panico", 5);
        PATTERNS.put("attacchi di panico", 5);

        // ===== Fatica =====
        PATTERNS.put("sono molto stanco", 3);
        PATTERNS.put("sono molto stanca", 3);
        PATTERNS.put("mi sento esausto", 4);
        PATTERNS.put("mi sento esausta", 4);
        PATTERNS.put("non ho energie", 4);
        PATTERNS.put("esaurimento fisico", 4);
        PATTERNS.put("esaurimento mentale", 4);
        PATTERNS.put("non dormo da giorni", 5);

        // ===== Tristezza =====
        PATTERNS.put("mi sento solo", 3);
        PATTERNS.put("mi sento sola", 3);
        PATTERNS.put("non sono felice", 3);
        PATTERNS.put("non provo più niente", 5);

        // ===== Burnout & Stress Cronico =====
        PATTERNS.put("burnout", 5);
        PATTERNS.put("stress cronico", 5);
        PATTERNS.put("non ce la faccio più", 4);
        PATTERNS.put("esaurimento nervoso", 5);

        // ===== Clima =====
        PATTERNS.put("fa caldo", 2);
        PATTERNS.put("fa troppo caldo", 3);
        PATTERNS.put("caldo insopportabile", 4);
        PATTERNS.put("fa freddo", 2);
        PATTERNS.put("fa troppo freddo", 3);
        PATTERNS.put("freddo insopportabile", 4);
        PATTERNS.put("umidità fastidiosa", 2);
        PATTERNS.put("umido", 1);
        PATTERNS.put("pioggia che non finisce", 2);
        PATTERNS.put("pioggia incessante", 2);
        PATTERNS.put("tutto bagnato", 1);
        PATTERNS.put("sole cocente", 3);
        PATTERNS.put("afoso", 2);
        PATTERNS.put("afa", 2);
        PATTERNS.put("temporale", 1);
        PATTERNS.put("vento forte", 1);
        PATTERNS.put("neve che non finisce", 2);
        PATTERNS.put("gelo", 3);
        PATTERNS.put("clima terribile", 3);
        PATTERNS.put("clima pessimo", 3);
        PATTERNS.put("clima orribile", 3);
        // Pattern climatici positivi
        PATTERNS.put("clima perfetto", -2);
        PATTERNS.put("clima bello", -1);
        
        // Clima lavorativo/psicologico
        PATTERNS.put("clima di terrore", 5);
        PATTERNS.put("clima tossico", 5);
        PATTERNS.put("clima psicologico", 3);
        PATTERNS.put("voglio licenziarmi", 5);
        PATTERNS.put("licenziarmi all'istante", 6);
        PATTERNS.put("sole bellissimo", -2);
        PATTERNS.put("giornata soleggiata", -2);
        PATTERNS.put("temperatura perfetta", -2);
        PATTERNS.put("aria fresca", -1);

        // ===== Stress Universitario =====
        // Esami e verifiche
        PATTERNS.put("esame domani", 3);
        PATTERNS.put("esame dopodomani", 3);
        PATTERNS.put("esami vicini", 3);
        PATTERNS.put("esami tra poco", 3);
        PATTERNS.put("esame tra pochi giorni", 3);
        PATTERNS.put("esame tra una settimana", 2);
        PATTERNS.put("esame tra due settimane", 2);
        PATTERNS.put("esame tra un mese", 1);
        PATTERNS.put("ho un esame", 2);
        PATTERNS.put("ho gli esami", 3);
        PATTERNS.put("ho tanti esami", 4);
        PATTERNS.put("esami infiniti", 4);
        PATTERNS.put("sessione d'esami", 3);
        PATTERNS.put("sessione terribile", 4);
        PATTERNS.put("sessione stressante", 3);
        PATTERNS.put("non ho studiato", 4);
        PATTERNS.put("non ho studiato niente", 5);
        PATTERNS.put("non ho studiato abbastanza", 4);
        PATTERNS.put("ho studiato poco", 3);
        PATTERNS.put("non ricordo niente", 3);
        PATTERNS.put("non mi ricordo nulla", 3);
        PATTERNS.put("dimentico tutto", 3);
        PATTERNS.put("tutto vuoto", 3);
        PATTERNS.put("testa vuota", 3);
        PATTERNS.put("voto basso", 2);
        PATTERNS.put("voto insufficiente", 3);
        PATTERNS.put("voto insufficienti", 3);
        PATTERNS.put("voto insufficiente", 3);
        PATTERNS.put("ho preso un 18", 2);
        PATTERNS.put("ho preso un 19", 1);
        PATTERNS.put("ho preso un 20", 1);
        PATTERNS.put("ho preso un voto basso", 2);
        PATTERNS.put("non ho passato", 3);
        PATTERNS.put("non ho passato l'esame", 3);
        PATTERNS.put("ho bocciato", 3);
        PATTERNS.put("ho bocciato l'esame", 3);
        PATTERNS.put("bocciatura", 3);
        PATTERNS.put("bocciato", 3);
        PATTERNS.put("rimandato", 3);
        PATTERNS.put("devo rifare l'esame", 3);
        PATTERNS.put("devo rifare gli esami", 4);
        PATTERNS.put("esame orale", 2);
        PATTERNS.put("esame scritto", 2);
        PATTERNS.put("esame pratico", 2);
        PATTERNS.put("esame difficile", 3);
        PATTERNS.put("esame impossibile", 4);
        PATTERNS.put("esame insopportabile", 4);
        PATTERNS.put("esame stressante", 3);
        PATTERNS.put("esame terrorizzante", 4);
        PATTERNS.put("esame che mi terrorizza", 4);
        PATTERNS.put("prova intermedia", 2);
        PATTERNS.put("prove intermedie", 3);
        PATTERNS.put("verifica", 1);
        PATTERNS.put("verifiche", 2);
        PATTERNS.put("compito in classe", 1);
        PATTERNS.put("compiti in classe", 2);
        PATTERNS.put("quiz", 1);
        PATTERNS.put("quizzes", 2);
        // Studio e carico di lavoro
        PATTERNS.put("troppo studio", 3);
        PATTERNS.put("studio troppo", 3);
        PATTERNS.put("studio tutte le ore", 3);
        PATTERNS.put("studio giorno e notte", 4);
        PATTERNS.put("non ho tempo per niente", 3);
        PATTERNS.put("non ho tempo per me", 3);
        PATTERNS.put("non ho tempo per gli amici", 2);
        PATTERNS.put("non ho tempo per la famiglia", 2);
        PATTERNS.put("non ho tempo per uscire", 2);
        PATTERNS.put("non ho tempo per rilassarmi", 3);
        PATTERNS.put("troppi compiti", 3);
        PATTERNS.put("troppi esercizi", 3);
        PATTERNS.put("troppi progetti", 3);
        PATTERNS.put("progetto universitario", 2);
        PATTERNS.put("progetto di gruppo", 2);
        PATTERNS.put("progetto di gruppo stressante", 3);
        PATTERNS.put("progetto di gruppo difficile", 3);
        PATTERNS.put("gruppo di studio", 1);
        PATTERNS.put("gruppo di studio problematico", 3);
        PATTERNS.put("non fanno niente nel gruppo", 3);
        PATTERNS.put("devo fare tutto io", 3);
        PATTERNS.put("tutto sulle mie spalle", 3);
        PATTERNS.put("materia difficile", 2);
        PATTERNS.put("materia impossibile", 3);
        PATTERNS.put("materia che non capisco", 3);
        PATTERNS.put("non capisco niente", 3);
        PATTERNS.put("non capisco nulla", 3);
        PATTERNS.put("non capisco questa materia", 3);
        PATTERNS.put("libro troppo difficile", 3);
        PATTERNS.put("libro che non capisco", 3);
        PATTERNS.put("appunti insufficienti", 2);
        PATTERNS.put("appunti mancanti", 2);
        PATTERNS.put("non ho gli appunti", 2);
        PATTERNS.put("slides non chiare", 2);
        PATTERNS.put("slides non sufficienti", 2);
        PATTERNS.put("lezione non chiara", 2);
        PATTERNS.put("lezioni non chiare", 2);
        PATTERNS.put("professore non chiaro", 2);
        PATTERNS.put("professore che non spiega", 2);
        PATTERNS.put("professore severo", 2);
        PATTERNS.put("professore terribile", 3);
        PATTERNS.put("professore impossibile", 3);
        PATTERNS.put("professore che mette ansia", 3);
        PATTERNS.put("professore che terrorizza", 4);
        PATTERNS.put("assistente non disponibile", 2);
        PATTERNS.put("nessuno mi aiuta", 3);
        PATTERNS.put("non trovo aiuto", 3);
        PATTERNS.put("non trovo nessuno che mi aiuti", 3);
        PATTERNS.put("tutti occupati", 2);
        // Scadenze
        PATTERNS.put("scadenza vicina", 3);
        PATTERNS.put("scadenza tra poco", 3);
        PATTERNS.put("scadenza domani", 4);
        PATTERNS.put("scadenza dopodomani", 4);
        PATTERNS.put("scadenza tra pochi giorni", 3);
        PATTERNS.put("troppe scadenze", 4);
        PATTERNS.put("scadenze tutte insieme", 4);
        PATTERNS.put("scadenze sovrapposte", 4);
        PATTERNS.put("scadenze che si sovrappongono", 4);
        PATTERNS.put("devo consegnare", 2);
        PATTERNS.put("devo consegnare domani", 4);
        PATTERNS.put("consegna in ritardo", 3);
        PATTERNS.put("non ho finito", 3);
        PATTERNS.put("non ho finito il progetto", 3);
        PATTERNS.put("non ho finito i compiti", 3);
        PATTERNS.put("non ho finito gli esercizi", 3);
        PATTERNS.put("non ho tempo di finire", 3);
        PATTERNS.put("non ce la faccio a finire", 4);
        PATTERNS.put("non riuscirò a finire", 4);
        // Carriera e laurea
        PATTERNS.put("fuori corso", 3);
        PATTERNS.put("fuori corso da anni", 4);
        PATTERNS.put("devo laurearmi", 2);
        PATTERNS.put("devo laurearmi presto", 3);
        PATTERNS.put("laurea che non arriva", 3);
        PATTERNS.put("non so se laurearmi", 3);
        PATTERNS.put("non so quando laurearmi", 2);
        PATTERNS.put("tesi stressante", 3);
        PATTERNS.put("tesi difficile", 3);
        PATTERNS.put("tesi che non va avanti", 3);
        PATTERNS.put("relatore non disponibile", 2);
        PATTERNS.put("relatore severo", 2);
        PATTERNS.put("relatore che mette ansia", 3);
        PATTERNS.put("temi di laurea difficili", 3);
        PATTERNS.put("non trovo il tema di laurea", 3);
        PATTERNS.put("non so cosa fare per la tesi", 3);
        PATTERNS.put("media bassa", 2);
        PATTERNS.put("media insufficiente", 3);
        PATTERNS.put("media che non basta", 3);
        PATTERNS.put("non ho la media sufficiente", 3);
        PATTERNS.put("non posso fare la magistrale", 3);
        PATTERNS.put("non posso fare la specialistica", 3);
        PATTERNS.put("non posso accedere al corso", 3);
        PATTERNS.put("non ho i requisiti", 2);
        // Pattern universitari positivi
        PATTERNS.put("esame andato bene", -3);
        PATTERNS.put("ho passato l'esame", -3);
        PATTERNS.put("esame superato", -3);
        PATTERNS.put("ho preso un 30", -4);
        PATTERNS.put("ho preso un 30L", -4);
        PATTERNS.put("voto alto", -2);
        PATTERNS.put("voto ottimo", -3);
        PATTERNS.put("materia che mi piace", -2);
        PATTERNS.put("professore bravo", -2);
        PATTERNS.put("professore che spiega bene", -2);
        PATTERNS.put("gruppo di studio bravo", -2);
        PATTERNS.put("progetto andato bene", -2);
        PATTERNS.put("tesi che va avanti", -2);
        PATTERNS.put("media alta", -2);
        PATTERNS.put("laurea vicina", -2);
        PATTERNS.put("ho laureato", -4);
        PATTERNS.put("mi sono laureato", -4);
        PATTERNS.put("mi sono laureata", -4);
        PATTERNS.put("superato l'esame", -3);
        PATTERNS.put("superato tutti gli esami", -4);
        PATTERNS.put("fine sessione", -3);

        // ===== Stress Lavorativo =====
        // Generale
        PATTERNS.put("lavoro stressante", 3);
        PATTERNS.put("lavoro che mi stressa", 3);
        PATTERNS.put("lavoro terribile", 4);
        PATTERNS.put("lavoro orribile", 4);
        PATTERNS.put("lavoro impossibile", 4);
        PATTERNS.put("lavoro insopportabile", 4);
        PATTERNS.put("non so come fare", 3);
        PATTERNS.put("non so come fare a lavoro", 3);
        PATTERNS.put("non ce la faccio più a lavoro", 4);
        PATTERNS.put("voglio mollare il lavoro", 4);
        PATTERNS.put("voglio lasciare il lavoro", 4);
        PATTERNS.put("voglio dimettermi", 4);
        PATTERNS.put("pensiero di dimettermi", 3);
        PATTERNS.put("voglio cambiare lavoro", 3);
        PATTERNS.put("cerco un nuovo lavoro", 2);
        // Carico di lavoro
        PATTERNS.put("troppo lavoro", 3);
        PATTERNS.put("carico di lavoro eccessivo", 4);
        PATTERNS.put("carico di lavoro troppo alto", 4);
        PATTERNS.put("carico di lavoro insopportabile", 4);
        PATTERNS.put("tanto lavoro", 3);
        PATTERNS.put("lavoro troppo", 3);
        PATTERNS.put("lavoro giorno e notte", 4);
        PATTERNS.put("lavoro fino a tardi", 3);
        PATTERNS.put("straordinari continui", 3);
        PATTERNS.put("sempre in straordinario", 3);
        PATTERNS.put("non ho tempo per niente", 3);
        PATTERNS.put("non ho tempo per me", 3);
        PATTERNS.put("non ho tempo per gli amici", 2);
        PATTERNS.put("non ho tempo per la famiglia", 2);
        PATTERNS.put("non ho tempo per uscire", 2);
        PATTERNS.put("non ho tempo per rilassarmi", 3);
        PATTERNS.put("non ho tempo di mangiare", 3);
        PATTERNS.put("mangio in piedi", 2);
        PATTERNS.put("mangio in fretta", 2);
        PATTERNS.put("non ho tempo di fare pausa", 3);
        PATTERNS.put("nessuna pausa", 3);
        PATTERNS.put("non mi posso permettere pause", 3);
        PATTERNS.put("tutto da fare", 3);
        PATTERNS.put("tutto sulle mie spalle", 3);
        PATTERNS.put("devo fare tutto io", 3);
        PATTERNS.put("nessuno mi aiuta", 3);
        PATTERNS.put("non trovo aiuto", 3);
        PATTERNS.put("colleghi che non aiutano", 2);
        PATTERNS.put("sotto organico", 3);
        PATTERNS.put("poche risorse", 2);
        PATTERNS.put("risorse insufficienti", 3);
        // Scadenze lavorative
        PATTERNS.put("scadenza lavorativa", 2);
        PATTERNS.put("scadenze lavorative", 3);
        PATTERNS.put("scadenza domani", 4);
        PATTERNS.put("scadenza dopodomani", 4);
        PATTERNS.put("scadenze tutte insieme", 4);
        PATTERNS.put("scadenze sovrapposte", 4);
        PATTERNS.put("scadenze che si sovrappongono", 4);
        PATTERNS.put("devo consegnare domani", 4);
        PATTERNS.put("devo consegnare oggi", 4);
        PATTERNS.put("devo finire oggi", 4);
        PATTERNS.put("devo finire domani", 4);
        PATTERNS.put("non ho finito", 3);
        PATTERNS.put("non ho finito il progetto", 3);
        PATTERNS.put("non ho tempo di finire", 3);
        PATTERNS.put("non ce la faccio a finire", 4);
        PATTERNS.put("non riuscirò a finire", 4);
        // Capo e colleghi
        PATTERNS.put("capo severo che mi urla contro", 5);
        PATTERNS.put("capo severo che urla contro", 5);
        PATTERNS.put("capo severo", 2);
        PATTERNS.put("capo terribile", 3);
        PATTERNS.put("capo impossibile", 3);
        PATTERNS.put("capo che mette ansia", 3);
        PATTERNS.put("capo che urla contro", 4);
        PATTERNS.put("capo che mi urla contro", 4);
        PATTERNS.put("capo che urla", 3);
        PATTERNS.put("capo che sgrida", 3);
        PATTERNS.put("capo che mi sgrida", 3);
        PATTERNS.put("capo che non capisce", 3);
        PATTERNS.put("capo che non ascolta", 3);
        PATTERNS.put("capo che non mi ascolta", 3);
        PATTERNS.put("capo che micromanaggia", 3);
        PATTERNS.put("collega problematico", 2);
        PATTERNS.put("collega difficile", 2);
        PATTERNS.put("collega che non lavora", 2);
        PATTERNS.put("collega che non fa niente", 3);
        PATTERNS.put("conflitto con un collega", 2);
        PATTERNS.put("discussione con un collega", 2);
        PATTERNS.put("litigio con un collega", 3);
        PATTERNS.put("conflitto con il capo", 3);
        PATTERNS.put("discussione con il capo", 3);
        PATTERNS.put("litigio con il capo", 4);
        PATTERNS.put("non vado d'accordo con il capo", 3);
        PATTERNS.put("non vado d'accordo con i colleghi", 3);
        PATTERNS.put("ambiente di lavoro tossico", 4);
        PATTERNS.put("ambiente di lavoro stressante", 3);
        PATTERNS.put("ambiente di lavoro difficile", 3);
        PATTERNS.put("ambiente di lavoro negativo", 3);
        // Progetti e attività
        PATTERNS.put("progetto difficile", 3);
        PATTERNS.put("progetto impossibile", 4);
        PATTERNS.put("progetto stressante", 3);
        PATTERNS.put("progetto che non va avanti", 3);
        PATTERNS.put("progetto bloccato", 3);
        PATTERNS.put("progetto che non decolla", 3);
        PATTERNS.put("riunione stressante", 2);
        PATTERNS.put("riunione terribile", 3);
        PATTERNS.put("riunione inutile", 2);
        PATTERNS.put("riunioni infinite", 3);
        PATTERNS.put("riunioni continue", 3);
        PATTERNS.put("riunione che dura ore", 3);
        PATTERNS.put("riunione senza fine", 3);
        PATTERNS.put("presentazione stressante", 2);
        PATTERNS.put("presentazione che mi terrorizza", 4);
        PATTERNS.put("presentazione importante", 2);
        PATTERNS.put("presentazione domani", 3);
        PATTERNS.put("meeting con il cliente", 2);
        PATTERNS.put("meeting con clienti", 3);
        PATTERNS.put("meeting stressante", 2);
        PATTERNS.put("cliente difficile", 2);
        PATTERNS.put("cliente impossibile", 3);
        PATTERNS.put("cliente che non capisce", 3);
        PATTERNS.put("cliente che urla", 3);
        // Carriera e stipendio
        PATTERNS.put("stipendio basso", 2);
        PATTERNS.put("stipendio insufficiente", 3);
        PATTERNS.put("non aumento di stipendio", 2);
        PATTERNS.put("nessun aumento", 2);
        PATTERNS.put("non viene promosso", 3);
        PATTERNS.put("non sono stato promosso", 3);
        PATTERNS.put("non sono stata promossa", 3);
        PATTERNS.put("nessuna promozione", 2);
        PATTERNS.put("lavoro che non mi piace", 2);
        PATTERNS.put("lavoro che non mi soddisfa", 2);
        PATTERNS.put("lavoro che non mi realizza", 2);
        PATTERNS.put("non sono appagato/a", 2);
        PATTERNS.put("non sono soddisfatto/a", 2);
        PATTERNS.put("non sono motivato/a", 2);
        PATTERNS.put("mancanza di motivazione", 2);
        PATTERNS.put("nessuna prospettiva", 2);
        PATTERNS.put("nessun futuro", 3);
        // Pattern lavorativi positivi
        PATTERNS.put("lavoro che mi piace", -2);
        PATTERNS.put("lavoro che mi soddisfa", -2);
        PATTERNS.put("lavoro che mi realizza", -2);
        PATTERNS.put("progetto andato bene", -2);
        PATTERNS.put("progetto finito", -2);
        PATTERNS.put("consegna andata bene", -2);
        PATTERNS.put("capo che mi ha elogiato", -3);
        PATTERNS.put("elogio dal capo", -3);
        PATTERNS.put("aumento di stipendio", -4);
        PATTERNS.put("promosso", -3);
        PATTERNS.put("sono stato promosso", -3);
        PATTERNS.put("sono stata promossa", -3);
        PATTERNS.put("colleghi bravi", -2);
        PATTERNS.put("colleghi che aiutano", -2);
        PATTERNS.put("ambiente di lavoro positivo", -3);
        PATTERNS.put("giornata lavorativa tranquilla", -2);
        PATTERNS.put("giornata lavorativa positiva", -2);
        PATTERNS.put("progetto completato", -2);
        PATTERNS.put("tutto andato bene", -3);

        // ===== Pattern Positivi (segnale esplicito) =====
        PATTERNS.put("giornata bella", -3);
        PATTERNS.put("bella giornata", -3);
        PATTERNS.put("giornata fantastica", -4);
        PATTERNS.put("tutto è andato bene", -3);
        PATTERNS.put("è andata bene", -2);
        PATTERNS.put("mi sono divertito", -2);
        PATTERNS.put("mi sono divertita", -2);
        PATTERNS.put("sono soddisfatto", -2);
        PATTERNS.put("sono soddisfatta", -2);
        PATTERNS.put("sono al settimo cielo", -4);
        PATTERNS.put("sto benissimo", -4);
        PATTERNS.put("sto bene", -2);
        PATTERNS.put("mi sento bene", -2);
        PATTERNS.put("mi sento benissimo", -4);
        PATTERNS.put("tutto perfetto", -3);

        // ===== Narrazioni Quotidiane Ulteriori =====
        PATTERNS.put("giornata intensa", 2);
        PATTERNS.put("giornata piena", 2);
        PATTERNS.put("svegliato stanco", 2);
        PATTERNS.put("svegliata stanca", 2);
        PATTERNS.put("alzato stanco", 2);
        PATTERNS.put("alzata stanca", 2);
        PATTERNS.put("senza sosta", 2);
        PATTERNS.put("corsa contro il tempo", 3);
        PATTERNS.put("giornata produttiva", -2);
        PATTERNS.put("bella serata", -2);
        PATTERNS.put("mi sono riposato", -2);
        PATTERNS.put("mi sono riposata", -2);
        PATTERNS.put("mi sono svegliato alle", 0);
        PATTERNS.put("mi sono svegliata alle", 0);
        PATTERNS.put("passata la mattina a", 0);
        PATTERNS.put("passato la mattina a", 0);
        PATTERNS.put("passato il pomeriggio a", 0);
        PATTERNS.put("passata il pomeriggio a", 0);
        PATTERNS.put("passata la sera a", 0);
        PATTERNS.put("passato la sera a", 0);
        PATTERNS.put("tutta la mattina a studiare", 3);
        PATTERNS.put("tutto il pomeriggio a studiare", 3);
        PATTERNS.put("tutto il giorno a studiare", 4);
        PATTERNS.put("tutta la giornata a studiare", 4);
        PATTERNS.put("tutta la mattina a lavorare", 3);
        PATTERNS.put("tutto il pomeriggio a lavorare", 3);
        PATTERNS.put("tutto il giorno a lavorare", 4);
        PATTERNS.put("tutta la giornata a lavorare", 4);
        PATTERNS.put("nessuna pausa pranzo", 3);
        PATTERNS.put("non ho fatto pausa", 3);
        PATTERNS.put("mangiato in fretta", 2);
        PATTERNS.put("mangiata in fretta", 2);
        PATTERNS.put("pranzo in ufficio", 1);
        PATTERNS.put("pranzo a scuola", 1);
        PATTERNS.put("pranzo all'università", 1);
        PATTERNS.put("in ritardo", 2);
        PATTERNS.put("arrivato in ritardo", 2);
        PATTERNS.put("arrivata in ritardo", 2);
        PATTERNS.put("perso il treno", 3);
        PATTERNS.put("perso l'autobus", 3);
        PATTERNS.put("perso il bus", 3);
        PATTERNS.put("traffico bloccato", 3);
        PATTERNS.put("traffico in coda", 2);
        PATTERNS.put("coda infinita", 3);
        PATTERNS.put("sera tranquilla", -2);
        PATTERNS.put("sera rilassante", -2);
        PATTERNS.put("mattina tranquilla", -2);
        PATTERNS.put("pomeriggio tranquillo", -2);
        PATTERNS.put("giornata tranquilla", -3);
        PATTERNS.put("mi terrorizza", 4);
        PATTERNS.put("mi ha terrorizzato", 4);
        PATTERNS.put("mi ha terrorizzata", 4);
        PATTERNS.put("non riuscirò mai", 4);
        PATTERNS.put("non riesco più", 3);
        PATTERNS.put("mi ha infastidito", 2);
        PATTERNS.put("mi ha infastidita", 2);
        PATTERNS.put("sbaglio anche", 3);
        PATTERNS.put("sbagliato anche", 3);
        PATTERNS.put("sbagliata anche", 3);
        PATTERNS.put("non dormo più da", 4);
        PATTERNS.put("non dormo da", 3);
        PATTERNS.put("perso il portafoglio", 3);
        PATTERNS.put("perso la borsa", 3);
        PATTERNS.put("perduto il portafoglio", 3);
        PATTERNS.put("perduta la borsa", 3);
        PATTERNS.put("giorno terribile", 4);
        PATTERNS.put("giornata terribile", 4);
        PATTERNS.put("non so come farcela", 4);
        PATTERNS.put("svegliato ogni", 3);
        PATTERNS.put("svegliata ogni", 3);
        PATTERNS.put("non riesco a smettere di pensare", 3);
        PATTERNS.put("non ho ancora iniziato", 3);
        PATTERNS.put("pesa", 2);
        PATTERNS.put("del voto", 1);
        PATTERNS.put("non ricordo niente", 3);
        PATTERNS.put("mi sento un fallimento", 4);
        PATTERNS.put("non ho più energia", 3);
        PATTERNS.put("caricato di troppe responsabilità", 3);
        PATTERNS.put("caricata di troppe responsabilità", 3);
        PATTERNS.put("non so come gestirle", 3);
        PATTERNS.put("non so come gestirlo", 3);
        PATTERNS.put("riunione terribile", 3);
        PATTERNS.put("sono stato attaccato da tutti", 4);
        PATTERNS.put("sono stata attaccata da tutti", 4);
        PATTERNS.put("ore consecutive", 3);
        PATTERNS.put("è stato orribile", 3);
        PATTERNS.put("non mi capisce", 3);
        PATTERNS.put("non mi capiscono", 3);
        PATTERNS.put("mi ha deluso", 3);
        PATTERNS.put("mi ha delusa", 3);
        PATTERNS.put("mi sento abbandonato", 4);
        PATTERNS.put("mi sento abbandonata", 4);
        PATTERNS.put("sto per impazzire", 4);
        PATTERNS.put("è terribile", 3);
        PATTERNS.put("giornata preferita", -3);
        PATTERNS.put("giornata preferito", -3);
        PATTERNS.put("vinto al concorso", -4);
        PATTERNS.put("vinta al concorso", -4);
        PATTERNS.put("passato l'esame", -3);
        PATTERNS.put("passata l'esame", -3);
        PATTERNS.put("massimo dei voti", -4);
        PATTERNS.put("uno schifo", 4);
        PATTERNS.put("mi sento uno schifo", 5);
        PATTERNS.put("concluso nulla", 3);
        PATTERNS.put("mi sento in colpa", 4);
        PATTERNS.put("non riesco a staccarmi", 3);
        PATTERNS.put("fuori programma", 3);
        PATTERNS.put("non ha spiegato bene", 3);
        PATTERNS.put("voti non migliorano", 3);
        PATTERNS.put("lascerò l'università", 4);
        PATTERNS.put("lasciare l'università", 4);
        PATTERNS.put("non risponde alle email", 3);
        PATTERNS.put("non risponde alle mie email", 3);
        PATTERNS.put("consegna della tesi", 3);
        PATTERNS.put("task urgenti", 3);
        PATTERNS.put("all'ultimo minuto", 2);
        PATTERNS.put("fare gli straordinari", 3);
        PATTERNS.put("non collaborano", 3);
        PATTERNS.put("lavoro più pesante", 3);
        PATTERNS.put("periodo di prova", 2);
        PATTERNS.put("nessuno mi affianca", 3);

    }

    public static PatternAnalysisResult analyzePatterns(String text) {

        PatternAnalysisResult result = new PatternAnalysisResult();

        if (text == null) {
            return result;
        }

        text = text.toLowerCase();

        // Ordina i pattern per lunghezza decrescente
        java.util.List<Map.Entry<String, Integer>> sortedPatterns = new java.util.ArrayList<>(PATTERNS.entrySet());
        sortedPatterns.sort((e1, e2) -> Integer.compare(e2.getKey().length(), e1.getKey().length()));

        boolean[] matchedIndices = new boolean[text.length()];

        for (Map.Entry<String, Integer> pattern : sortedPatterns) {
            String key = pattern.getKey();
            int idx = text.indexOf(key);
            while (idx != -1) {
                boolean overlap = false;
                for (int i = idx; i < idx + key.length(); i++) {
                    if (matchedIndices[i]) {
                        overlap = true;
                        break;
                    }
                }

                if (!overlap) {
                    for (int i = idx; i < idx + key.length(); i++) {
                        matchedIndices[i] = true;
                    }

                    int val = pattern.getValue();
                    result.addScore(val);

                    result.addIndicator(
                            "Pattern contestuale: \""
                                    + key
                                    + "\" (" + (val > 0 ? "+" : "") + val + ")"
                    );
                }

                idx = text.indexOf(key, idx + 1);
            }
        }

        return result;

    }


}