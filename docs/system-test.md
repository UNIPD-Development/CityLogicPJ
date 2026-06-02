# DOCUMENTO DI SYSTEM TEST (ST) - SIMCITY REPLICA APP

---

## 1. Stato Iniziale e Configurazione di Default

### ST-01: Validazione dei parametri di Baseline all'Avvio
* **Pre-condizioni:** L'applicazione viene avviata in modalità nuova partita.
* **Passi di Test:**
    1. Avviare l'applicazione.
    2. Verificare lo stato della griglia di gioco.
    3. Verificare i valori iniziali dei contatori nella barra di stato.
* **Risultati Attesi:**
    * [cite_start]La griglia di gioco iniziale deve essere completamente vuota[cite: 3].
    * [cite_start]Il budget iniziale deve essere impostato esattamente a 1000[cite: 3].
    * [cite_start]Il contatore della Popolazione deve essere pari a 0[cite: 3].
    * [cite_start]La voce relativa all'Inquinamento (Pollution) deve essere visibile e configurata[cite: 3].
    * [cite_start]Il livello di Felicità (Happiness) iniziale deve essere impostato a 50[cite: 3].
    * [cite_start]Il contatore dei passi temporali (Tick) deve mostrare il valore iniziale[cite: 3].
    * [cite_start]La politica cittadina attiva di default (Policy) deve essere impostata su "Green"[cite: 3].

---

## 2. Gestione Catastrofi Casuali e Registro Storico (Log)

### ST-02: Algoritmo di Trigger delle Catastrofi e Pattern di Notifica
* **Pre-condizioni:** La simulazione è attiva ed è presente almeno un edificio sulla griglia.
* **Passi di Test:**
    1. Lasciare avanzare la simulazione per osservare il comportamento ad ogni incremento temporale.
    2. [cite_start]Attendere o forzare l'attivazione di una catastrofe casuale (come un incendio o un'ondata di caldo)[cite: 2].
* **Risultati Attesi:**
    * [cite_start]Una catastrofe ha una specifica probabilità percentuale di verificarsi ad ogni tick di gioco[cite: 2].
    * [cite_start]Tutti gli edifici interessati dall'evento catastrofico devono ricevere una notifica automatica immediata mediante l'implementazione dell'Observer Pattern[cite: 2].

### ST-03: Impatto sulle Metriche e Funzionamento del Log di Sistema
* **Pre-condizioni:** Una catastrofe casuale viene attivata dal sistema.
* **Passi di Test:**
    1. Verificare l'andamento istantaneo dei parametri globali della città.
    2. Aprire l'interfaccia del registro degli eventi (Log).
    3. Verificare il comportamento visivo del testo all'aggiunta di nuovi record.
* **Risultati Attesi:**
    * [cite_start]Le statistiche globali della città (felicità, consumi o budget) devono subire un malus negativo istantaneo[cite: 3].
    * [cite_start]L'orario di inizio e di fine della catastrofe deve essere registrato accuratamente nel log per consentire l'analisi dello storico della simulazione nel tempo[cite: 3].
    * [cite_start]Ogni nuova riga di evento aggiunta deve utilizzare un tag di intestazione `h4` dedicato ai log (`h4log`)[cite: 3].
    * [cite_start]L'interfaccia utente del log deve scorrere automaticamente verso il basso per mostrare le voci più recenti[cite: 3].
    * [cite_start]Le righe di registro precedenti non devono essere sovrascritte, preservando la cronologia completa della partita[cite: 3].

---

## 3. Interfaccia Utente e Ispezione delle Celle (Tooltip)

### ST-04: Visualizzazione dei Dettagli della Cella tramite Mouse Hover
* **Pre-condizioni:** Sulla griglia sono presenti elementi costruiti e aree non edificate.
* **Passi di Test:**
    1. Passare con il cursore del mouse sopra una cella occupata o vuota della griglia.
    2. Osservare la comparsa del widget informativo (tooltip).
* **Risultati Attesi:**
    * [cite_start]Il sistema deve mostrare un tooltip informativo al passaggio del mouse per comprendere rapidamente cosa è stato costruito[cite: 3].
    * [cite_start]Il tooltip deve mostrare le coordinate spaziali della cella espresse nella forma `[row, col]`[cite: 3].
    * [cite_start]Il tooltip deve indicare esplicitamente lo stato di occupazione della cella[cite: 3].
    * [cite_start]Il tooltip deve specificare il tipo di struttura presente[cite: 3].
    * [cite_start]Il tooltip deve elencare gli effetti visibili attivi, compresi gli impatti continui o di natura negativa[cite: 3].

---

## 4. Persistenza dei Dati (Save & Load)

### ST-05: Meccanismo di Salvataggio e Ripristino della Partita
* **Pre-condizioni:** La città ha subito modifiche (edifici posizionati, tick avanzati, metriche variate).
* **Passi di Test:**
    1. [cite_start]Fare clic sul pulsante "Save" presente nell'interfaccia utente[cite: 4].
    2. [cite_start]Verificare la creazione del file nel file system locale[cite: 4].
    3. Chiudere l'applicazione o azzerare la sessione corrente.
    4. [cite_start]Eseguire l'azione di caricamento (Load) della partita[cite: 5].
* **Risultati Attesi:**
    * [cite_start]Il click sul pulsante "Save" deve generare un file JSON strutturato denominato esattamente `citylogic_save.json`[cite: 4].
    * [cite_start]Il file deve salvare lo stato logico della città al secondo esatto in cui è stato eseguito il comando[cite: 4].
    * [cite_start]Dopo aver eseguito il caricamento (Load), tutti i parametri fondamentali (metriche, popolazione, ecc.) devono essere ripristinati senza errori urbani o economici[cite: 5].

---

## 5. Regole di Business e Algoritmi di Bilanciamento Urbano

[cite_start]Questa suite convalida le formule e le interazioni tra i diversi elementi di gioco all'avanzamento della simulazione tramite il comando "Next"[cite: 6].

| ID Test | Zona / Struttura | Azione di Test | Risultato Atteso / Regola di Business |
| :--- | :--- | :--- | :--- |
| **ST-06** | Zona Industriale | [cite_start]Costruzione di una fabbrica sulla griglia[cite: 5]. | [cite_start]Generazione di un incremento del reddito cittadino combinato con un aumento dell'inquinamento locale pari al 30%[cite: 5]. |
| **ST-07** | Zona Residenziale & Centrale Elettrica | [cite_start]Posizionamento di una zona residenziale entro un raggio di 3 celle da una centrale (`PowerPlant`)[cite: 5]. | [cite_start]La zona residenziale cresce più velocemente rispetto alla norma, ottenendo un bonus di +5 all'ampiezza di sviluppo[cite: 5]. |
| **ST-08** | Parco | [cite_start]Posizionamento di una struttura ricreativa "Parco"[cite: 5]. | [cite_start]Applicazione di un impatto positivo (+) sulle scelte strategiche e sui parametri circostanti[cite: 5]. |
| **ST-09** | Negozi | [cite_start]Posizionamento di una struttura commerciale "Negozi"[cite: 5]. | [cite_start]Generazione di un impatto di sviluppo economico moderato sulle metriche di gioco[cite: 5]. |
| **ST-10** | Infrastruttura Stradale | [cite_start]Collegamento delle aree tramite una strada (`Road`)[cite: 5]. | [cite_start]Soddisfacimento del requisito di connettività minima necessario per le decisioni di sviluppo urbano[cite: 5]. |
| **ST-11** | Strumento Demolisci | [cite_start]Selezione ed esecuzione del comando di demolizione su una cella occupata[cite: 6]. | [cite_start]Rimozione della struttura preesistente per liberare il piano di pianificazione, evidenziando graficamente la cella con un colore neutro[cite: 6]. |