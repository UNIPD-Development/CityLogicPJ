# SimCity Lite Engine Project
**Software Engineering Exam Project — A.A. 2025-26**

Havaianas' group
Giulio Fastro
Giada Izzo
Angela Muggioli
Edoardo Ongaro



## 1. Descrizione del Progetto

CityLogic è un motore di simulazione urbana rule-based scritto in Java.
L'utente gestisce la crescita di una città su una griglia logica 20×20, posizionando edifici e infrastrutture, attivando politiche cittadine e avanzando la simulazione tick per tick.

**City Health** è l'indicatore sintetico del benessere della città, calcolato da:
- **Budget** — disponibilità finanziaria del comune
- **Population** — numero di residenti
- **Pollution** — livello di inquinamento (0–100)
- **Happiness** — benessere dei cittadini (0–100)

### Design Pattern implementati

Il progetto applica quattro pattern GoF/architetturali. La scelta di ciascuno è motivata da un preciso principio di design — per la trattazione completa vedere [`docs/design.md`](docs/design.md).

- Strategy: `CityPolicy` — Permette di cambiare il calcolo di reddito e inquinamento a runtime senza modificare le classi Building
- Factory: `BuildingFactory` — Il motore non dipende dalle classi concrete degli edifici; facilita il testing con mock factory
- Observer: `CityObserver` — Dashboard e logger ricevono aggiornamenti senza che il motore conosca la UI (Dependency Inversion)
- MVC: `CityController` + `CityDashboard` -Separa la logica di dominio dalla presentazione; il dominio è testabile senza Swing 


## 2. Requisiti di Sistema

- **Java (JDK)**: versione minima 17
- **Maven**: versione minima 3.8+
- **Sistema Operativo**: Windows / macOS / Linux
- **RAM consigliata**: 256 MB

Verificare la versione Java installata:
```bash
java -version
```


## 3. Installazione e Avvio

### 3.1 Clonare il repository
```bash
git clone https://github.com/<team>/citylogic.git
cd citylogic
```

### 3.2 Compilare il progetto
```bash
mvn clean package -DskipTests
```

### 3.3 Avviare l'applicazione
```bash
# Eseguire il fat JAR con tutte le dipendenze incluse
java -jar target/citylogic-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Si aprirà la finestra Swing **CityLogic Dashboard**.

### 3.4 Eseguire i test
```bash
mvn test
```
Il report JUnit verrà generato `test-report.txt` oppure si possono trovare i singoli test nella cartella `target/surefire-reports/`..


## 4. Utilizzo dell'Applicazione

### Interfaccia grafica
- **Griglia (20×20)**: click sinistro su una cella per posizionare l'edificio selezionato; click destro per rimuoverlo.
- **Selettore tipo edificio**: sceglie il tipo da costruire (`residential`, `industrial`, `commercial`, `powerplant`, `park`, `road`).
- **Next Tick**: avanza la simulazione di un'unità temporale.
- **Green / Industrial Policy**: cambia la politica attiva (Strategy Pattern).
- **Save City**: salva lo stato in `citylogic_save.json` nella directory corrente.
- **Load City**: carica uno stato precedentemente salvato.


> **Nota per l'utente**: la griglia non ha feedback sonoro né animazioni; tutta l'informazione di stato è nella barra superiore e nel log in basso.

> **Nota per il valutatore**: le regole di simulazione (es. crescita residenziale condizionata alla presenza di energia) sono descritte in dettaglio nel documento di design [`docs/design.md`](docs/design.md).


### Legenda colori griglia
Verde: Residential
Arancio: Industrial
Blu: Commercial
Giallo: PowerPlant
Verde chiaro: Park
Grigio: Road

### Regola importante
Le zone **Residential** crescono con velocità doppia (+10 pop/tick) solo se esiste una **PowerPlant** entro raggio 3 celle (distanza di Chebyshev).


## 5. Struttura del Progetto

```
citylogic/
├── pom.xml
├── README.md
├── docs/
│   ├── design.md          ← documento di design (UML, pattern)
│   └── system-test.md     ← risultati system test
└── src/
    ├── main/java/it/unipd/citylogic/
    │   ├── Main.java
    │   ├── model/buildings/   Building, Residential, Industrial, Commercial,
    │   │                      PowerPlant, Park, Road
    │   ├── model/grid/        Cell, UrbanGrid
    │   ├── model/city/        CityState, CitySnapshot
    │   ├── model/disaster/    DisasterManager
    │   ├── engine/            SimulationEngine
    │   ├── policy/            CityPolicy, GreenPolicy, IndustrialExpansionPolicy
    │   ├── factory/           BuildingFactory, DefaultBuildingFactory
    │   ├── observer/          CityObserver, StatusLogger
    │   ├── persistence/       SaveManager
    │   └── ui/                CityController, CityDashboard
    └── test/java/it/unipd/citylogic/
        ├── model/city/        CityStateTest
        ├── engine/            SimulationEngineTest
        ├── policy/            PolicyTest
        ├── factory/           BuildingFactoryTest
        └── persistence/       SaveManagerTest
```


## 6. Librerie Principali Utilizzate

- **Jackson Databind 2.17.1** — Serializzazione JSON (save/load).
  Scelto rispetto a Gson per il supporto nativo alle annotazioni
  `@JsonTypeInfo` e `@JsonSubTypes`, indispensabili per la
  serializzazione polimorfica della gerarchia `Building`.

- **JUnit Jupiter 5.10.2** — Unit testing.
  Usato con Maven Surefire per la generazione automatica del report
  in `target/surefire-reports/`.

- **Java Swing (JDK 17)** — Dashboard grafica.
  Scelto per la disponibilità nativa nel JDK senza dipendenze
  aggiuntive; la UI è rigorosamente separata dalla logica (MVC).


## 7. API Esterne

Nessuna API esterna di terze parti. L'applicazione è completamente self-contained.


## 8. Strumenti AI Utilizzati

Tutto il contenuto generato con AI è stato revisionato, compreso e motivato dal team.

- **User Stories** — Bozza iniziale delle 12 storie tramite Claude Opus 4.7 adattivo;
  riviste e adattate dal team su Jira.

- **Design UML** — Skeleton iniziale di class diagram e sequence
  diagrams; raffinati manualmente dal team.

- **Codice** — Claude Code - Generazione boilerplate (building classes, Jackson
  config, Swing layout); ogni classe è stata compresa e motivata.

- **Unit Test** — Claude Code - Edge case per `SimulationEngineTest` e `PolicyTest`
  (es. budget negativo, griglia vuota).
