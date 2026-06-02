package policy;

// Industrial Expansion Policy

 /*     - Pollution modifier: ×1.30  (+30%)
        - Income modifier:    ×1.20  (+20%)
 */
public class IndustrialExpansionPolicy implements CityPolicy {

    @Override
    public double applyPollutionEffect(double basePollution) {
        return basePollution * 1.30;
    }

    @Override
    public double applyIncomeEffect(double baseIncome) {
        return baseIncome * 1.20;
    }

    @Override
    public String getName() { return "IndustrialExpansionPolicy"; }

    @Override
    public String toString() { return "Industrial Expansion (+20% income, +30% pollution)"; }
}
