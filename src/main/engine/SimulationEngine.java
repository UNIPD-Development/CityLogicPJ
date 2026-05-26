package engine;

import model.buildings.Building;
import model.buildings.ResidentialBuilding;
import model.city.CityState;
import model.grid.UrbanGrid;
import observer.CityObserver;
import policy.CityPolicy;
import policy.GreenPolicy;

import java.util.ArrayList;
import java.util.List;



 /*Observers are stored here (not in CityState) so that the state object
 stays a pure data container suitable for JSON serialisation.
 */

//orchestrates each time step ("tick").
public class SimulationEngine {

    private static final int POWER_RADIUS = 3; // Chebyshev distance for power coverage

    private final UrbanGrid  grid;
    private final CityState  state;
    private CityPolicy       policy;

    // Registered observers
    private final List<CityObserver> observers = new ArrayList<>();

    // Constructor 

    public SimulationEngine(UrbanGrid grid, CityState state) {
        this.grid   = grid;
        this.state  = state;
        this.policy = new GreenPolicy(); // default policy
    }

   
    public void tick() {
        List<Building> buildings = grid.getAllBuildings();

        // Mark residential buildings as powered
        for (Building b : buildings) {
            if (b instanceof ResidentialBuilding res) {
                boolean powered = grid.hasPowerSourceNearby(b.getRow(), b.getCol(), POWER_RADIUS);
                res.setPowered(powered);
            }
        }

        // Apply building's effect
        for (Building b : buildings) {
            b.applyEffect(state, policy);
        }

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

    public void addObserver(CityObserver o)    { observers.add(o); }
    public void removeObserver(CityObserver o) { observers.remove(o); }

    private void notifyObservers() {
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

    public UrbanGrid getGrid()   { return grid;  }
    public CityState getState()  { return state; }
}