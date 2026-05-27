package model.buildings;

import model.city.CityState;
import policy.CityPolicy;

/**
  Per-tick effect:
  - Population  +5
  - Budget      -2  
   - Happiness   +1

 */
public class ResidentialBuilding extends Building {

   //  commento operativo: sarà da aggiungere nel SimilationEngine
    private boolean powered = false;

    public ResidentialBuilding() {}

    public ResidentialBuilding(int row, int col) {
        super("Residential", row, col);
    }

    @Override
    public void applyEffect(CityState state, CityPolicy policy) {
        int popGrowth = powered ? 10 : 5;
        state.setPopulation(state.getPopulation() + popGrowth);
        state.setBudget(state.getBudget() - 2);
        state.setHappiness(Math.min(100, state.getHappiness() + 1));
    }

    // check the PowerSource for the rule :  "population bonus is doubled when a PowerPlant exists within radius 3"
    @Override public boolean isPowerSource()    { return false; }
    @Override public String  getDescription()   { return "House: +pop, -budget, +happiness"; }
    @Override public int getEnergyConsumption() { return 2; }
    @Override public int getPlacementCost()     { return 80; }

    public boolean isPowered()          { return powered; }
    public void    setPowered(boolean p){ this.powered = p; }
}
