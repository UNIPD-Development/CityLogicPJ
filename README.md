# CityLogic — SimCity Lite Engine

### Progetto d'Esame di Ingegneria del Software — A.A. 2025-2026

**Gruppo Havaianas**

* Giulio Fastro
* Giada Izzo
* Angela Muggioli
* Edoardo Ongaro



# 1. Descrizione del Progetto

**CityLogic** è un motore di simulazione urbana rule-based sviluppato in Java.

L'utente gestisce la crescita di una città costruendo edifici e infrastrutture su una griglia logica 20×20, applicando politiche cittadine e avanzando la simulazione attraverso unità temporali discrete (*tick*).

L'obiettivo è mantenere una città sostenibile e in crescita bilanciando sviluppo economico, popolazione, consumo energetico, felicità dei cittadini e impatto ambientale.



# 2. Funzionalità Principali

* Costruzione di edifici su una griglia 20×20
* Simulazione urbana tick-based
* Gestione del budget cittadino
* Crescita e monitoraggio della popolazione
* Sistema energetico
* Sistema di inquinamento ambientale
* Indicatore di felicità dei cittadini
* Politiche cittadine modificabili a runtime
* Gestione di eventi e disastri
* Salvataggio e caricamento dello stato della città
* Dashboard desktop Swing
* Dashboard Web con monitoraggio in tempo reale
* REST API per esposizione delle metriche della simulazione



# 3. Metriche della Città

Lo stato della città viene monitorato attraverso le seguenti metriche:

* **Budget** — disponibilità finanziaria del comune
* **Population** — numero totale di residenti
* **Pollution** — livello di inquinamento (0–100)
* **Happiness** — benessere medio dei cittadini (0–100)
* **Energy** — energia disponibile nel sistema

## City Health

**City Health** rappresenta un indicatore sintetico dello stato complessivo della città.

Il valore viene calcolato combinando:

* Budget
* Population
* Happiness
* Energy
* Pollution (fattore penalizzante)

Il risultato finale viene normalizzato nell'intervallo **0–100**, dove valori più elevati indicano una città maggiormente prospera e sostenibile.



# 4. Ciclo di Simulazione

La simulazione avanza tramite il pulsante **Next Tick**.

Ad ogni tick vengono eseguite le seguenti operazioni:

1. Aggiornamento degli effetti prodotti dagli edifici.
2. Applicazione della politica cittadina attiva.
3. Aggiornamento delle metriche della città.
4. Eventuale gestione di eventi o disastri.
5. Calcolo del nuovo valore di City Health.
6. Notifica degli observer registrati.

Questo approccio rende il comportamento del motore deterministico e facilmente testabile.



# 5. Architettura e Design Pattern

Il progetto applica quattro pattern GoF/architetturali. La scelta di ciascuno è motivata da un preciso principio di design — per la trattazione completa vedere [`docs/design.md`](docs/design.md).

- **Strategy**: `CityPolicy` — Permette di cambiare il calcolo di reddito e inquinamento a runtime senza modificare le classi Building
- **Factory**: `BuildingFactory` — Il motore non dipende dalle classi concrete degli edifici; facilita il testing con mock factory
- **Observer**: `CityObserver` — Dashboard e logger ricevono aggiornamenti senza che il motore conosca la UI (Dependency Inversion)
- **MVC**: `CityController` + `CityDashboard` — Separa la logica di dominio dalla presentazione; il dominio è testabile senza Swing



# 6. Requisiti di Sistema

* Java JDK 17 o superiore
* Maven 3.8 o superiore
* Windows, macOS o Linux
* RAM consigliata: 512 MB

Verifica della versione Java:

```bash
java -version
```



# 7. Installazione e Avvio

## 7.1 Clonazione del Repository

```bash
git clone https://github.com/<team>/citylogic.git
cd citylogic
```

## 7.2 Compilazione

```bash
mvn clean package -DskipTests
```

## 7.3 Avvio dell'Applicazione

```bash
java -jar target/citylogic-1.0-SNAPSHOT.jar
```

All'avvio vengono eseguiti:

* Apertura della dashboard Swing
* Avvio del server web embedded sulla porta 8080



# 8. Dashboard Web
Apribile tramite il pulsante da interfaccia (per aggiornamento grafici il tempo impiegato è di 5 secondi dall'apertura della pagina del browser)
oppure con l'applicazione in esecuzione, aprire il browser all'indirizzo:

```text
http://localhost:8080
```

La dashboard web mostra:

* Budget
* Population
* Pollution
* Happiness
* Energy
* City Health

Sono inoltre disponibili:

* Grafici storici delle metriche (ultimi 100 tick)
* Aggiornamento automatico ogni 5 secondi
* Banner di allerta in caso di disastro attivo

La dashboard web è esclusivamente di monitoraggio; il controllo della simulazione rimane affidato all'interfaccia Swing.

Il report JUnit viene generato in `test-report.txt` e nei file individuali in `target/surefire-reports/`.



# 9. Utilizzo dell'Applicazione

## Griglia

* Click sinistro: posizionamento edificio
* Click destro: rimozione edificio

## Tipologie di Edifici

* Residential
* Industrial
* Commercial
* PowerPlant
* Park
* Road

## Controlli Disponibili

### Next Tick

Avanza la simulazione di un'unità temporale.

### Green Policy

Attiva una politica orientata alla riduzione dell'inquinamento.

### Industrial Policy

Attiva una politica orientata alla crescita economica e industriale.

### Save City

Salva lo stato corrente della città nel file:

```text
citylogic.json
```

### Load City

Ripristina una città precedentemente salvata.



# 10. Legenda Colori

| Colore       | Tipo        |
| ------------ | ----------- |
| Verde Scuro  | Residential |
| Arancione    | Industrial  |
| Blu          | Commercial  |
| Giallo       | PowerPlant  |
| Verde Chiaro | Park        |
| Grigio       | Road        |



# 11. Regole di Simulazione

## Crescita Residenziale

Le zone **Residential** aumentano la popolazione di:

```text
+5 abitanti per tick
```

La crescita raddoppia a:

```text
+10 abitanti per tick
```

quando è presente almeno una **PowerPlant** entro una distanza di Chebyshev pari a 3 celle.

Questa regola simula la necessità di infrastrutture energetiche per sostenere l'espansione urbana.



# 12. Struttura del Progetto

```text
citylogic/
├── pom.xml
├── README.md
├── docs/
│   └── design.md
└── src/
    ├── main/
    │   ├── Main.java
    │   ├── engine/
    │   ├── model/
    │   │   ├── buildings/
    │   │   ├── city/
    │   │   ├── grid/
    │   │   └── disaster/
    │   ├── policy/
    │   ├── factory/
    │   ├── observer/
    │   ├── persistence/
    │   ├── ui/
    │   ├── web/
    │   └── resources/
    │       └── static/
    └── test/
```



# 13. Esecuzione dei Test

Eseguire tutti i test:

```bash
mvn test
```

I report vengono generati in:

```text
target/surefire-reports/
```

e nel file:

```text
test-report.txt
```



# 14. Librerie Utilizzate

## Jackson Databind 2.17.1

Utilizzato per:

* serializzazione JSON
* persistenza dello stato della città

La libreria supporta la serializzazione polimorfica della gerarchia `Building` tramite:

* `@JsonTypeInfo`
* `@JsonSubTypes`

## Spring Boot 3.3.4

Utilizzato per:

* server web embedded
* REST API
* dashboard web

Espone gli endpoint:

```text
/api/state
/api/history
```

## Chart.js 4.4.0

Utilizzato per la visualizzazione dei grafici storici nella dashboard web.

## JUnit Jupiter 5.10.2

Framework di unit testing utilizzato insieme a Maven Surefire.

## Java Swing

Framework grafico utilizzato per la dashboard desktop secondo il pattern MVC.



# 15. Strumenti AI Utilizzati

L'utilizzo di strumenti AI è stato limitato a supporto della produttività e della generazione di materiale preliminare.

## User Stories

Bozza iniziale delle user stories generata tramite Claude Opus e successivamente revisionata e adattata dal team.

## Design UML

Generazione di una struttura preliminare di:

* Domain Model
* System Sequence Diagram
* Design Class Diagram
* Internal Sequence Diagram

tramite NotebookLM, successivamente raffinata manualmente.

## Codice

Claude Code è stato utilizzato per generare:

* boilerplate delle classi Building
* configurazione Jackson
* layout Swing
* layer Web Spring Boot

Ogni componente è stato revisionato, compreso e integrato manualmente dal team.

## Unit Test

Claude Code è stato utilizzato come supporto per la generazione di casi limite relativi a:

* SimulationEngine
* Policy
* DisasterManager

in scenari quali:

* budget negativo
* griglia vuota
* disastri deterministici

Tutti gli artefatti generati tramite strumenti AI sono stati revisionati, verificati e adattati dal team prima dell'integrazione nel progetto.
