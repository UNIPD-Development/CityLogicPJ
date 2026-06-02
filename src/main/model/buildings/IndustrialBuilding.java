package model.buildings;

import model.city.CityState;
import policy.CityPolicy;


 
 /* Per-tick effect:
- Budget     +15  (scaled by active policy income modifier)
- Pollution  +4  (scaled by active policy pollution modifier)
- Happiness  -2   
 */
public class IndustrialBuilding extends Building {

    
    private static final double BASE_INCOME    = 15.0;
<<<<<<< HEAD
   
=======
>>>>>>> 2d6b3765ad85110387a982b95cb803483a28533c
    private static final double BASE_POLLUTION = 4.0;

    public IndustrialBuilding() {}

    public IndustrialBuilding(int row, int col) {
        super("Industrial", row, col);
    }

    @Override
    public void applyEffect(CityState state, CityPolicy policy) {
        double income    = policy.applyIncomeEffect(BASE_INCOME);
        double pollution = policy.applyPollutionEffect(BASE_POLLUTION);

        state.setBudget(state.getBudget() + income);
        state.setPollution(Math.min(100, state.getPollution() + pollution));
        state.setHappiness(Math.max(0, state.getHappiness() - 2));
    }

    @Override public boolean isPowerSource()    { return false; }
    @Override public String  getDescription()   { return "Factory: +budget, +pollution, -happiness"; }
    @Override public int getEnergyConsumption() { return 8; }
    @Override public int getPlacementCost()     { return 200; }
}
