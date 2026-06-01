package policy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link GreenPolicy} and {@link IndustrialExpansionPolicy}.
 * Validates that each strategy correctly scales pollution and income.
 */
class PolicyTest {

    @Test
    @DisplayName("GreenPolicy reduces pollution by 30%")
    void testGreenPollution() {
        CityPolicy policy = new GreenPolicy();
        assertEquals(7.0, policy.applyPollutionEffect(10.0), 0.001);        
    }

    @Test
    @DisplayName("GreenPolicy reduces income by 20%")
    void testGreenIncome() {
        CityPolicy policy = new GreenPolicy();
        assertEquals(8.0, policy.applyIncomeEffect(10.0), 0.001);
    }

    @Test
    @DisplayName("IndustrialExpansionPolicy increases pollution by 30%")
    void testIndustrialPollution() {
        CityPolicy policy = new IndustrialExpansionPolicy();
        assertEquals(13.0, policy.applyPollutionEffect(10.0), 0.001);
    }

    @Test
    @DisplayName("IndustrialExpansionPolicy increases income by 20%")
    void testIndustrialIncome() {
        CityPolicy policy = new IndustrialExpansionPolicy();
        assertEquals(12.0, policy.applyIncomeEffect(10.0), 0.001);
    }

    @Test
    @DisplayName("Policies have correct names")
    void testPolicyNames() {
        assertEquals("GreenPolicy",              new GreenPolicy().getName());
        assertEquals("IndustrialExpansionPolicy",new IndustrialExpansionPolicy().getName());
    }

    @Test
    @DisplayName("Green policy pollution is always less than industrial for same input")
    void testGreenVsIndustrial() {
        CityPolicy green      = new GreenPolicy();
        CityPolicy industrial = new IndustrialExpansionPolicy();
        double base = 50.0;
        assertTrue(green.applyPollutionEffect(base) < industrial.applyPollutionEffect(base));
        assertTrue(green.applyIncomeEffect(base)    < industrial.applyIncomeEffect(base));
    }
}
