# SimCity Lite Engine Project
**Software Engineering Exam Project — A.A. 2025-26**

Havaianas' group:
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
- **Energy** — energia totale del sistema

### Design Pattern implementati

Il progetto applica quattro pattern GoF/architetturali. La scelta di ciascuno è motivata da un preciso principio di design — per la trattazione completa vedere [`docs/design.md`](docs/design.md).

- **Strategy**: `CityPolicy` — Permette di cambiare il calcolo di reddito e inquinamento a runtime senza modificare le classi Building
- **Factory**: `BuildingFactory` — Il motore non dipende dalle classi concrete degli edifici; facilita il testing con mock factory
- **Observer**: `CityObserver` — Dashboard e logger ricevono aggiornamenti senza che il motore conosca la UI (Dependency Inversion)
- **MVC**: `CityController` + `CityDashboard` — Separa la logica di dominio dalla presentazione; il dominio è testabile senza Swing


## 2. Requisiti di Sistema

- **Java (JDK)**: versione minima 17
- **Maven**: versione minima 3.8
- **Sistema Operativo**: Windows / macOS / Linux
- **RAM consigliata**: 256 MB
- **Browser**: qualsiasi browser moderno (per la web dashboard)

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

### 3.2 Compilare e pacchettizzare
```bash
mvn clean package -DskipTests
```

### 3.3 Avviare l'applicazione
```bash
java -jar target/citylogic-1.0-SNAPSHOT.jar
```

All'avvio si apre la finestra Swing **CityLogic Dashboard** e viene avviato il server web integrato sulla porta **8080**.

### 3.4 Web Dashboard

Mentre l'applicazione è in esecuzione, aprire nel browser:
```
http://localhost:8080
```

La dashboard mostra in tempo reale (aggiornamento ogni 5 secondi):
- Valori correnti di Budget, Population, Pollution, Happiness, Energy, City Health
- Grafici storici per ogni metrica (ultimi 100 tick)
- Banner di allerta in caso di disastro attivo

La simulazione rimane controllata dalla finestra Swing; la web dashboard è di sola lettura.

### 3.5 Eseguire i test
```bash
mvn test
```
Il report JUnit viene generato in `test-report.txt` e nei file individuali in `target/surefire-reports/`.


## 4. Utilizzo dell'Applicazione

### Interfaccia Swing
- **Griglia (20×20)**: click sinistro per posizionare l'edificio selezionato; click destro per rimuoverlo.
- **Selettore tipo edificio**: sceglie il tipo da costruire (`residential`, `industrial`, `commercial`, `powerplant`, `park`, `road`).
- **Next Tick**: avanza la simulazione di un'unità temporale.
- **Green / Industrial Policy**: cambia la politica attiva (Strategy Pattern).
- **Save City**: salva lo stato in `citylogic.json` nella directory corrente.
- **Load City**: carica uno stato precedentemente salvato.

<<<<<<< HEAD

=======
>>>>>>> 2d6b3765ad85110387a982b95cb803483a28533c
### Legenda colori griglia

| Colore       | Tipo        |
|--------------|-------------|
| Verde scuro  | Residential |
| Arancio      | Industrial  |
| Blu          | Commercial  |
| Giallo       | PowerPlant  |
| Verde chiaro | Park        |
| Grigio       | Road        |

### Regola importante
Le zone **Residential** crescono con velocità doppia (+10 pop/tick) solo se esiste una **PowerPlant** entro raggio 3 celle (distanza di Chebyshev).


## 5. Struttura del Progetto

```
citylogic/
├── pom.xml
├── README.md
├── docs/
│   └── design.md                 ← documento di design (UML, pattern)
└── src/
    ├── main/
    │   ├── Main.java
    │   ├── engine/               SimulationEngine
    │   ├── model/
    │   │   ├── buildings/        Building, Residential, Industrial,
    │   │   │                     Commercial, PowerPlant, Park, Road
    │   │   ├── city/             CityState
    │   │   ├── grid/             Cell, UrbanGrid
    │   │   └── disaster/         DisasterManager
    │   ├── policy/               CityPolicy, GreenPolicy,
    │   │                         IndustrialExpansionPolicy
    │   ├── factory/              BuildingFactory, DefaultBuildingFactory
    │   ├── observer/             CityObserver, StatusLogger
    │   ├── persistence/          SaveManager
    │   ├── ui/                   CityController, CityDashboard
    │   ├── web/                  WebConfig, CityApiController,
    │   │                         CityMetricsService
    │   └── resources/
    │       ├── application.properties
    │       └── static/           index.html, style.css, dashboard.js
    └── test/
        ├── engine/               SimulationEngineTest
        ├── factory/              BuildingFactoryTest
        ├── model/city/           CityStateTest
        ├── model/disaster/       DisasterManagerTest
        ├── model/grid/           UrbanGridTest
        ├── persistence/          SaveManagerTest
        ├── policy/               PolicyTest
        └── ui/                   CityControllerTest
```


## 6. Librerie Principali Utilizzate

- **Jackson Databind 2.17.1** — Serializzazione JSON (save/load).
  Scelto per il supporto nativo alle annotazioni `@JsonTypeInfo` e `@JsonSubTypes`,
  indispensabili per la serializzazione polimorfica della gerarchia `Building`.

- **Spring Boot 3.3.4** — Server web embedded (Tomcat) e REST API.
  Espone gli endpoint `/api/state` e `/api/history` consumati dalla web dashboard.
  Avviato in background dallo stesso processo della Swing UI.

- **Chart.js 4.4.0** — Grafici interattivi nella web dashboard (caricato da CDN).

- **JUnit Jupiter 5.10.2** — Unit testing.
  Usato con Maven Surefire per la generazione automatica del report
  in `target/surefire-reports/`.

- **Java Swing (JDK 17)** — Dashboard grafica principale.
  Disponibile nativamente nel JDK senza dipendenze aggiuntive;
  la UI è rigorosamente separata dalla logica (MVC).


## 7. Strumenti AI Utilizzati


- **User Stories** — Bozza iniziale delle 12 storie tramite Claude Opus 4.7;
  riviste e adattate dal team su Jira.

- **Design UML** — Notebooklm — Skeleton iniziale di domain model, system sequence diagrams, design class model   e internal sequence diagrams; raffinati manualmente dal team.

- **Codice** — Claude Code — Generazione boilerplate (building classes, Jackson config,
  Swing layout, Spring Boot web layer); ogni classe è stata compresa e motivata.

- **Unit Test** — Claude Code — Edge case per `SimulationEngineTest`, `PolicyTest`,
  `DisasterManagerTest` (es. budget negativo, griglia vuota, disastri deterministici).
