package model.buildings;

import model.city.CityState;
import policy.CityPolicy;

/** Per-tick effect:
  - Budget     -1  
 - Happiness  +0.5 
 */
public class Road extends Building {

    public Road() {}

    public Road(int row, int col) {
        super("Road", row, col);
    }

    @Override
    public void applyEffect(CityState state, CityPolicy policy) {
        state.setBudget(state.getBudget() - 1);
        state.setHappiness(state.getHappiness()+ 0.5);
    }

    @Override public boolean isPowerSource()    { return false; }
    @Override public String  getDescription()   { return "Road: connectivity, -budget"; }
    @Override public int getEnergyConsumption() { return 0; }
    @Override public int getPlacementCost()     { return 50; }
}
