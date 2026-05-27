package model.buildings;

import model.city.CityState;
import policy.CityPolicy;

/** Per-tick effect:
 - Happiness  +5
 - Budget     -3  
 - Pollution  -2  
 */
public class Park extends Building {

    public Park() {}

    public Park(int row, int col) {
        super("Park", row, col);
    }

    @Override
    public void applyEffect(CityState state, CityPolicy policy) {
        state.setHappiness(Math.min(100, state.getHappiness() + 5));
        state.setBudget(state.getBudget() - 3);
        state.setPollution(Math.max(0, state.getPollution() - 2));
    }

    @Override public boolean isPowerSource()    { return false; }
    @Override public String  getDescription()   { return "Park: +happiness, -budget, -pollution"; }
    @Override public int getEnergyConsumption() { return 0; }
    @Override public int getPlacementCost()     { return 100; }
}
