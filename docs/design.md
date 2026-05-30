### DESIGN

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
Questo modello definisce la struttura effettiva del codice, i tipi di dato e l'assegnazione delle responsabilità. Per garantire flessibilità e manutenibilità, sono stati applicati i seguenti Design Pattern:
- **Strategy Pattern**: Utilizzato per la gestione delle policy cittadine. L'interfaccia `CityPolicy` permette di alternare a runtime diverse strategie di calcolo (es. `GreenPolicy` o `IndustrialPolicy`) mantenendo il controller indipendente dalle regole specifiche.
- **Polimorfismo**: Applicato per gli effetti degli edifici. La classe astratta `Building` definisce il metodo `applyEffect()`, implementato in modo specifico dalle sottoclassi (`Residential`, `Industrial`), evitando complessi blocchi condizionali nel codice.

![alt text](img/image-4.png)

### 4. Internal Sequence Diagrams 
A differenza degli SSD, questi diagrammi mostrano la collaborazione interna tra gli oggetti software creati per completare un'operazione. Ad esempio, per `nextTick()`, il controller `CityGame` itera sugli elementi della griglia e delega agli oggetti `Building` l'applicazione dei loro effetti, sfruttando la `CityPolicy` attiva per calcolare le modifiche prima di aggiornare le statistiche globali.

-Posizionamento di un edificio: 

![alt text](img/image-5.png)

-Avanzare il tempo: 

![alt text](img/image-6.png)

-Salva/Carica città: 

![alt text](img/image-9.png)