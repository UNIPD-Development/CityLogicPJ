# DESIGN

### 1. Domain Model:
Il Modello di Dominio rappresenta le classi concettuali del mondo reale del nostro simulatore cittadino, identificando entità chiave come `CityState`, `Building` e `Grid` e le loro relazioni. Questo modello aiuta a colmare il divario rappresentazionale tra i requisiti e l'implementazione software.

![alt text](img/domain_model.png)

### 2. System Sequence Diagrams
Questi diagrammi illustrano le interazioni dinamiche dall'esterno, trattando il sistema come una scatola nera. Mostrano gli eventi generati dall'attore (il Sindaco) per gli scenari principali, come la costruzione di un edificio (`placeBuilding`), l'avanzamento del tempo (`nextTick`) e la gestione dei salvataggi, evidenziando le risposte e le alternative logiche.

-Posizionare un edificio: 

![alt text](img/image-1.png)

-Avanzare il tempo: 

![alt text](img/image-3.png)

-Salva/Carica città: 

![alt text](img/image-7.png)

-Policy: 

![alt text](img/image-8.png)

### 3. Design Class Model

![alt text](img/image-4.png)

#### 3.1 Strategy — `CityPolicy`

L'interfaccia `CityPolicy` definisce due metodi: `applyPollutionEffect(double)` e `applyIncomeEffect(double)`. Le implementazioni concrete sono `GreenPolicy` (inquinamento ×0.7, reddito ×0.8) e `IndustrialExpansionPolicy` (inquinamento ×1.3, reddito ×1.2).

`SimulationEngine` mantiene un riferimento a `CityPolicy` e lo inietta negli edifici a ogni tick. Il cambio di strategia avviene a runtime tramite `setPolicy()` senza toccare alcuna classe Building — nessun `if/else` sulla policy all'interno del dominio.

**Motivazione**: Open/Closed Principle — aggiungere una nuova policy richiede solo una nuova classe, non modificare il motore.

#### 3.2 Factory — `BuildingFactory`

L'interfaccia `BuildingFactory` espone un unico metodo `create(String type, int row, int col)`. L'implementazione `DefaultBuildingFactory` mappa la stringa al costruttore concreto corretto (`ResidentialBuilding`, `IndustrialBuilding`, ecc.).

`CityController` usa solo l'interfaccia: non conosce le classi concrete degli edifici. Nei test, la factory può essere sostituita con un mock senza toccare il controller.

**Motivazione**: Dependency Inversion — il controller dipende dall'astrazione, non dalle implementazioni concrete.

#### 3.3 Observer — `CityObserver`

L'interfaccia `CityObserver` definisce `onCityUpdate(CityState state)`. `SimulationEngine` mantiene una lista di observer e chiama `notifyObservers()` al termine di ogni tick.

Implementazioni registrate a runtime:
- `StatusLogger` — scrive lo stato sulla console
- `CityDashboard` (Swing) — aggiorna la finestra grafica
- `CityMetricsService` (web) — accumula uno storico degli ultimi 100 tick per i grafici della web dashboard

Il motore non conosce né Swing né Spring Boot: dipende solo dall'interfaccia `CityObserver`.

**Motivazione**: Dependency Inversion e separazione delle preoccupazioni — aggiungere un nuovo subscriber (es. un logger su file) richiede zero modifiche al motore.

#### 3.4 MVC — `CityController` / `CityDashboard`

`CityController` (Controller) media tutte le interazioni tra la View e il dominio:
- riceve le azioni dell'utente (`nextTick`, `placeBuilding`, `removeBuilding`, `setPolicy`, `save`, `load`)
- delega a `SimulationEngine` senza esporre i dettagli interni alla View

`CityDashboard` (View Swing) implementa `CityObserver`: si aggiorna passivamente quando il motore notifica un cambiamento, senza polling. Non contiene logica di dominio.

**Motivazione**: il dominio è testabile in isolamento senza istanziare alcuna finestra Swing.

#### 3.5 Polimorfismo — gerarchia `Building`

La classe astratta `Building` definisce `applyEffect(CityState, CityPolicy)`. Ogni sottoclasse (`ResidentialBuilding`, `IndustrialBuilding`, `CommercialBuilding`, `PowerPlant`, `Park`, `Road`) sovrascrive il metodo con i propri effetti specifici.

`SimulationEngine` itera su tutti gli edifici della griglia e chiama `applyEffect()` su ciascuno: nessun `instanceof`, nessun `switch` sul tipo.

#### 3.6 Web Layer — Spring Boot REST API

La web dashboard è un'aggiunta ortogonale al dominio, che non modifica alcuna classe esistente.

`WebConfig` (`@SpringBootApplication`) avvia un server Tomcat embedded nello stesso processo della Swing UI, ricevendo il `CityController` già istanziato tramite un riferimento statico condiviso.

`CityMetricsService` (`@Service`) implementa `CityObserver` e si registra automaticamente al motore alla costruzione. Mantiene un buffer circolare degli ultimi 100 `TickSnapshot` (tick, budget, population, pollution, happiness, energy, cityHealth), accessibile in modo thread-safe.

`CityApiController` (`@RestController`) espone due endpoint GET:
- `/api/state` — stato corrente della città (JSON)
- `/api/history` — array degli snapshot storici per i grafici

La web dashboard (`index.html` + `dashboard.js`) effettua polling ogni 5 secondi e aggiorna i grafici Chart.js senza ricaricare la pagina. È di **sola lettura**: la simulazione rimane controllata dalla Swing UI.

### 4. Internal Sequence Diagrams 
A differenza degli SSD, questi diagrammi mostrano la collaborazione interna tra gli oggetti software creati per completare un'operazione. Ad esempio, per `nextTick()`, il controller `CityGame` itera sugli elementi della griglia e delega agli oggetti `Building` l'applicazione dei loro effetti, sfruttando la `CityPolicy` attiva per calcolare le modifiche prima di aggiornare le statistiche globali.

-Posizionamento di un edificio: 

![alt text](img/image-5.png)

-Avanzare il tempo: 

![alt text](img/image-6.png)

-Salva/Carica città: 

![alt text](img/image-9.png)