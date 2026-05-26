package policy;

//Green Policy – Strategy implementation.

 
 /*  
    - Pollution modifier: ×0.70  (–30%)
     - Income modifier:    ×0.90  (–10%)
 */
public class GreenPolicy implements CityPolicy {

    @Override
    public double applyPollutionEffect(double basePollution) {
        return basePollution * 0.70;
    }

    @Override
    public double applyIncomeEffect(double baseIncome) {
        return baseIncome * 0.90;
    }

    @Override
    public String getName() { return "GreenPolicy"; }

    @Override
    public String toString() { return "Green Policy (low pollution, -10% income)"; }
}
