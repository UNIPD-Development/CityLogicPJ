package model.city;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link CityState}.
 * Tests clamping, initial values, tick increment and getCityHealth().
 */
class CityStateTest {

    private CityState state;

    @BeforeEach
    void setUp() {
        state = new CityState();
    }

    @Test
    @DisplayName("Initial state has correct default values")
    void testInitialValues() {
        assertEquals(1000.0, state.getBudget(),     0.001);
        assertEquals(0,      state.getPopulation());
        assertEquals(0.0,    state.getPollution(),  0.001);
        assertEquals(50.0,   state.getHappiness(),  0.001);
        assertEquals(0,      state.getTick());
    }

    @Test
    @DisplayName("Pollution is clamped between 0 and 100")
    void testPollutionClamping() {
        state.setPollution(150);
        assertEquals(100.0, state.getPollution(), 0.001);

        state.setPollution(-10);
        assertEquals(0.0, state.getPollution(), 0.001);
    }

    @Test
    @DisplayName("Happiness is clamped between 0 and 100")
    void testHappinessClamping() {
        state.setHappiness(200);
        assertEquals(100.0, state.getHappiness(), 0.001);

        state.setHappiness(-5);
        assertEquals(0.0, state.getHappiness(), 0.001);
    }

    @Test
    @DisplayName("Population cannot be negative")
    void testPopulationNonNegative() {
        state.setPopulation(-100);
        assertEquals(0, state.getPopulation());
    }

    @Test
    @DisplayName("Budget can't go negative ")
    void testBudgetCannotBeNegative() {
        state.setBudget(-500);
        assertEquals(0.0, state.getBudget(), 0.001);
    }

    @Test
    @DisplayName("incrementTick increases tick by 1")
    void testIncrementTick() {
        state.incrementTick();
        state.incrementTick();
        assertEquals(2, state.getTick());
    }

    @Test
    @DisplayName("getCityHealth returns value in [0,100]")
    void testCityHealthRange() {
        double health = state.getCityHealth();
        assertTrue(health >= 0 && health <= 100, "Health should be in [0,100], got: " + health);
    }

    @Test
    @DisplayName("getCityHealth is higher with low pollution and high happiness")
    void testCityHealthImproves() {
        state.setHappiness(100);
        state.setPollution(0);
        state.setBudget(5000);
        double goodHealth = state.getCityHealth();

        state.setHappiness(0);
        state.setPollution(100);
        state.setBudget(0);
        double badHealth = state.getCityHealth();

        assertTrue(goodHealth > badHealth);
    }
}
