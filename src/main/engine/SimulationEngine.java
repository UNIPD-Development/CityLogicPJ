package engine;

import model.buildings.Building;
import model.buildings.ResidentialBuilding;
import model.city.CityState;
import model.disaster.DisasterManager;
import model.grid.UrbanGrid;
import observer.CityObserver;
import policy.CityPolicy;
import policy.GreenPolicy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import model.grid.GridPosition;



 /*Observers are stored here (not in CityState) so that the state object
 stays a pure data container suitable for JSON serialisation.
 */

//orchestrates each time step ("tick").
public class SimulationEngine {

    private static final int POWER_RADIUS = 3; // Chebyshev distance for power coverage

    private final UrbanGrid  grid;
    private final CityState  state;
    private volatile CityPolicy       policy;

    private final List<CityObserver>  observers          = new CopyOnWriteArrayList<>();
    private final DisasterManager     disasterManager;
    private volatile List<String>     lastDisasterEvents = new ArrayList<>();

    // Constructor

    public SimulationEngine(UrbanGrid grid, CityState state) {
        this(grid, state, new DisasterManager());
    }

    /** Package-private: allows tests to inject a controlled DisasterManager. */
    SimulationEngine(UrbanGrid grid, CityState state, DisasterManager disasterManager) {
        this.grid            = grid;
        this.state           = state;
        this.policy          = new GreenPolicy();
        this.disasterManager = disasterManager;
    }

   
    public void tick() {
        List<Building> buildings = grid.getAllBuildings();

        // Mark residential buildings as powered
        for (Building b : buildings) {
            if (b instanceof ResidentialBuilding res) {
                boolean powered = grid.hasPowerSourceNearby(new GridPosition(b.getRow(), b.getCol()), POWER_RADIUS);
                res.setPowered(powered);
            }
        }

        // Apply building's effect
        for (Building b : buildings) {
            b.applyEffect(state, policy);
        }

        // Process random disasters
        lastDisasterEvents = disasterManager.processTick(state, buildings, grid);
        for (String ev : lastDisasterEvents) System.out.println(ev);

        // Energy balance: PowerPlant produces, buildings consume.
        // During heat wave: consumption x2, production /2.
        // Re-fetch after disasters: a fire may have removed a building from the grid.
        boolean heatWave = disasterManager.isHeatWaveActive();
        List<Building> aliveBuildings = grid.getAllBuildings();
        double production   = aliveBuildings.stream().mapToDouble(Building::getEnergyProduction).sum();
        double consumption  = aliveBuildings.stream().mapToDouble(Building::getEnergyConsumption).sum();
        if (heatWave) {
            production  /= 2.0;
            consumption *= 2.0;
        }
        state.setEnergy(state.getEnergy() + production - consumption); // setEnergy clamps to >= 0

        /*  Natural drift
         Pollution - 1% per tick 
         Happiness drifts toward 50 by 0.5 if no other influence */
        state.setPollution(state.getPollution() * 0.99);
        double happiness = state.getHappiness();
        if (happiness > 50) state.setHappiness(happiness - 0.5);
        else if (happiness < 50) state.setHappiness(happiness + 0.5);

        // Advance tick and notify
        state.incrementTick();
        notifyObservers();
    }

    // Observer management 

    public void reset() {
        grid.clear();
        state.reset();
        disasterManager.reset();
        policy = new GreenPolicy();
        lastDisasterEvents = new ArrayList<>();
        notifyObservers();
    }

    public void addObserver(CityObserver o)    { observers.add(o); }
    public void removeObserver(CityObserver o) { observers.remove(o); }

    public void notifyObservers() {
        for (CityObserver o : observers) o.onCityUpdate(state);
    }

    //Policy

    //Swaps policy at runtime 
    public void setPolicy(CityPolicy policy) {
        this.policy = policy; //The change takes effect on the next tick.
        System.out.println("[ENGINE] Policy changed to: " + policy.getName());
    }

    public CityPolicy getPolicy() { return policy; }

    //  Accessors Methods

    public UrbanGrid        getGrid()               { return grid; }
    public CityState        getState()              { return state; }
    public DisasterManager  getDisasterManager()    { return disasterManager; }
    public List<String>     getLastDisasterEvents() { return Collections.unmodifiableList(lastDisasterEvents); }
}