# DOCUMENTO DI SYSTEM TEST (ST) - COMPREHENSIVE REPORT
**Progetto:** SimCity Replica App  
**File di Specifica di Riferimento:** user-stories.pages  
**Copertura:** 13 / 13 User Stories (US)  

---

## MODULO 1: Configurazione Iniziale e Baseline

### ST-01: Verifica dello Stato Iniziale e Valori di Default (US #1)
* **Pre-condizioni:** Avvio dell'applicazione per una nuova sessione di gioco (griglia pulita).
* **Passi di Test:**
    1. Lanciare l'applicazione.
    2. Ispezionare visivamente la barra delle metriche e l'area della mappa.
* **Risultati Attesi:**
    * La griglia di gioco deve essere completamente vuota[cite: 1].
    * Il budget iniziale deve corrispondere esattamente a `1000`[cite: 1].
    * La popolazione iniziale deve essere pari a `0`[cite: 1].
    * Il livello di Felicità (Happiness) deve partire da un valore di `50`[cite: 1].
    * I parametri di Inquinamento (Pollution) e i passi temporali (Tick) devono essere inizializzati correttamente[cite: 1].
    * La politica di default attiva deve mostrare il valore "Green"[cite: 1].

---

## MODULO 2: Gestione Ciclo di Vita delle Catastrofi Casuali

### ST-02: Algoritmo di Trigger Temporale dei Disastri (US #2)
* **Pre-condizioni:** La simulazione è avviata ed è in esecuzione.
* **Passi di Test:**
    1. Far avanzare la simulazione per un ciclo continuo di tick.
    2. Monitorare il sistema di generazione eventi (es. incendi o ondate di caldo)[cite: 1].
* **Risultati Attesi:**
    * Ogni catastrofe casuale deve possedere una specifica percentuale di probabilità di verificarsi calcolata ad ogni singolo tick di gioco[cite: 1].

### ST-03: Disseminazione degli Eventi via Observer Pattern (US #3)
* **Pre-condizioni:** Sulla griglia sono presenti diversi edifici; una catastrofe viene innescata dal sistema[cite: 1].
* **Passi di Test:**
    1. Ispezionare la reazione logica delle strutture situate nell'area d'impatto del disastro.
* **Risultati Attesi:**
    * Tutti gli edifici interessati dall'evento devono ricevere una notifica automatica e simultanea dell'accaduto mediante l'implementazione software dell'Observer Pattern[cite: 1].

### ST-04: Calcolo del Malus Istantaneo sulle Metriche Globali (US #4)
* **Pre-condizioni:** La simulazione ha valori stabili di felicità, consumi e budget; si verifica una catastrofe[cite: 1].
* **Passi di Test:**
    1. Registrare i valori delle metriche globali un tick prima e un tick dopo l'inizio del disastro.
* **Risultati Attesi:**
    * Le statistiche globali della città (felicità, consumi o budget) devono subire un decremento (malus) istantaneo non appena la catastrofe colpisce l'area[cite: 1].

### ST-05: Tracciamento Storico di Inizio e Fine Catastrofe (US #5)
* **Pre-condizioni:** Una catastrofe si genera e successivamente si esaurisce.
* **Passi di Test:**
    1. Aprire l'interfaccia o il file di log della simulazione per analizzare la cronologia temporale.
* **Risultati Attesi:**
    * L'esatto momento di inizio e l'esatto momento di fine di ciascun evento registrato devono essere inseriti nel log storico per consentire l'analisi della simulazione nel tempo[cite: 1].

---

## MODULO 3: Interfaccia Utente e Sistema di Logging

### ST-06: Comportamento Visivo e Integrità del Log UI (US #6)
* **Pre-condizioni:** Il sistema sta generando eventi continui nella partita corrente.
* **Passi di Test:**
    1. Aprire l'interfaccia utente dedicata ai log di gioco.
    2. Verificare l'aggiunta di nuove righe di record e l'orientamento della visualizzazione.
* **Risultati Attesi:**
    * Ogni riga inserita nel log utente deve utilizzare la formattazione con tag di intestazione `h4log`[cite: 1].
    * L'interfaccia di log deve scorrere automaticamente verso il basso alla comparsa di nuovi record[cite: 1].
    * Le righe di registro precedentemente scritte non devono mai essere sovrascritte[cite: 1].

### ST-07: Ispezione Interattiva della Cella tramite Tooltip (US #7)
* **Pre-condizioni:** Sulla mappa sono presenti strutture differenziate ed elementi di territorio liberi.
* **Passi di Test:**
    1. Muovere il cursore del mouse sopra una cella specifica della griglia di gioco.
    2. Leggere le informazioni visualizzate all'interno del box a comparsa.
* **Risultati Attesi:**
    * Il passaggio del mouse deve attivare istantaneamente un tooltip informativo per comprendere rapidamente cosa è stato costruito sulla cella[cite: 1].
    * Il tooltip deve mostrare obbligatoriamente: le coordinate cartesiane in formato `[row, col]`, lo stato di occupazione, il tipo di struttura e gli effetti visibili attivi (inclusi eventuali impatti continui o negativi)[cite: 1].

---

## MODULO 4: Finanze, Stato della Città e Persistenza

### ST-08: Gestione del Deficit Finanziario e Indicatore City Health (US #8)
* **Pre-condizioni:** Le spese urbane superano i fondi attualmente disponibili nel budget.
* **Passi di Test:**
    1. Portare il budget oltre la soglia dello zero tramite costruzioni o malus.
    2. Controllare la stabilità software e l'indicatore dello stato di salute cittadino.
* **Risultati Attesi:**
    * Il budget può scendere a zero o assumere un valore negativo (contrassegnato dal segno meno) per consentire il risanamento delle finanze senza che l'applicazione sperimenti crash di sistema[cite: 1].
    * L'andamento deve riflettersi in modo coerente sull'indicatore della "City Health"[cite: 1].

### ST-09: Meccanismo di Serializzazione e Salvataggio Sessione (US #9)
* **Pre-condizioni:** La simulazione si trova in uno stato avanzato con dati modificati.
* **Passi di Test:**
    1. Cliccare sul pulsante d'interfaccia "Save".
    2. Accedere alla directory locale dell'applicazione.
* **Risultati Attesi:**
    * L'azione di salvataggio deve generare un file fisico di persistenza denominato esattamente `citylogic_save.json`[cite: 1].
    * Il file JSON deve memorizzare fedelmente l'intero stato logico e lo snapshot della partita[cite: 1].

### ST-10: Ripristino e Caricamento senza Errori (US #10)
* **Pre-condizioni:** È presente un file `citylogic_save.json` valido nel percorso di sistema.
* **Passi di Test:**
    1. Eseguire la funzione di caricamento (Load) dall'interfaccia principale.
* **Risultati Attesi:**
    * Il sistema deve ripristinare fedelmente tutte le metriche memorizzate (popolazione, budget, ecc.) in modo pulito, senza sollevare eccezioni latenti o generare successivi errori urbani o economici[cite: 1].

---

## MODULO 5: Algoritmi di Bilanciamento e Modifiche Urbane

### ST-11: Bilanciamento della Zona Industriale (US #11)
* **Pre-condizioni:** La mappa di simulazione ha celle disponibili per l'edificazione.
* **Passi di Test:**
    1. Posizionare un blocco di tipo Zona Industriale (Fabbrica) sulla mappa.
    2. Monitorare i contatori delle metriche globali associati all'ambiente e all'economia.
* **Risultati Attesi:**
    * La costruzione di fabbriche deve generare un incremento del reddito finanziario della città, applicando simultaneamente un aumento del tasso di inquinamento locale quantificato esattamente al 30%[cite: 1].

### ST-12: Algoritmo di Prossimità della Centrale Elettrica (US #12)
* **Pre-condizioni:** Presenza di una struttura di tipo Centrale Elettrica (`PowerPlant`) attiva sulla mappa.
* **Passi di Test:**
    1. Edificare una Zona Residenziale a una distanza minore o uguale a 3 celle dalla `PowerPlant`.
    2. Monitorare il tasso di sviluppo di quest'ultima cella rispetto a zone distanti.
* **Risultati Attesi:**
    * Le zone residenziali situate entro un raggio d'azione di 3 celle dalla centrale devono registrare una crescita accelerata (più veloce rispetto al normale)[cite: 1].
    * Il sistema deve applicare un bonus fisso di `+5` all'ampiezza di crescita dell'edificio residenziale interessato[cite: 1].

### ST-13: Logica degli Elementi Urbani, Strumento Demolisci e Avanzamento Tick (US #13)
* **Pre-condizioni:** L'utente interagisce con il pannello delle strutture e la barra dei comandi di avanzamento.
* **Passi di Test:**
    1. Costruire elementi di tipo Parco, Negozi e Strada (`Road`) sulla mappa e valutarne gli impatti.
    2. Selezionare lo strumento di demolizione ed applicarlo su una cella precedentemente occupata.
    3. Cliccare sul pulsante d'interfaccia "Next".
* **Risultati Attesi:**
    * Il posizionamento delle strutture deve applicare correttamente gli impatti strategici previsti dalle regole di gioco: impatto positivo per il Parco, impatto moderato per i Negozi, e garanzia della connettività minima per la struttura Road[cite: 1].
    * L'azione del comando di demolizione deve rimuovere la struttura preesistente per liberare il piano di pianificazione della cella, reimpostandola visivamente con un colore neutro[cite: 1].
    * La pressione del pulsante "Next" deve far avanzare la simulazione al tick successivo in modo coerente e sincronizzato, aggiornando le voci del menu a tendina (dropdown) ed i relativi tag `h4`[cite: 1].