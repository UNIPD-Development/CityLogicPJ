
import model.city.CityState;
import policy.CityPolicy;

/**
  Per-tick effect:
 - Budget     -5  (operating cost)
  - Pollution  +8  (scaled by policy)
 */
public class PowerPlant extends Building {

    private static final double BASE_POLLUTION = 8.0;

    public PowerPlant() {}

    public PowerPlant(int row, int col) {
        super("PowerPlant", row, col);
    }

    @Override
    public void applyEffect(CityState state, CityPolicy policy) {
        double pollution = policy.applyPollutionEffect(BASE_POLLUTION); 
        
        state.setBudget(state.getBudget() - 5);
        state.setPollution(Math.min(100, state.getPollution() + pollution));
    }

    /** Returns true — this entity enables nearby residential growth. */
    @Override public boolean isPowerSource()  { return true; }
   //  @Override public String  getDescription() { return "Power Plant: enables residential growth, +pollution, -budget"; }
}
