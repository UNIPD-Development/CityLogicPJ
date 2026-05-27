package model.buildings;

import model.city.CityState;
import policy.CityPolicy;

/**
Per-tick effect:
- Budget     +8  (scaled by policy)
- Pollution  +1  (scaled by policy)
- Happiness  +1
 */
public class CommercialBuilding extends Building {

    private static final double BASE_INCOME    = 8.0;
    private static final double BASE_POLLUTION = 1.0;

    public CommercialBuilding() {}

    public CommercialBuilding(int row, int col) {
        super("Commercial", row, col);
    }

    @Override
    public void applyEffect(CityState state, CityPolicy policy) {
        state.setBudget(state.getBudget() + policy.applyIncomeEffect(BASE_INCOME));
        state.setPollution(Math.min(100, state.getPollution() + policy.applyPollutionEffect(BASE_POLLUTION)));
        state.setHappiness(Math.min(100, state.getHappiness() + 1));
    }

    @Override public boolean isPowerSource()    { return false; }
    @Override public String  getDescription()   { return "Shop: +budget, +happiness, low pollution"; }
    @Override public int getEnergyConsumption() { return 4; }
    @Override public int getPlacementCost()     { return 150; }
}
