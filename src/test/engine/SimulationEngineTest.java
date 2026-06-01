package engine;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import factory.DefaultBuildingFactory;
import model.buildings.Building;
import model.city.CityState;
import model.disaster.DisasterManager;
import model.grid.UrbanGrid;
import policy.GreenPolicy;
import policy.IndustrialExpansionPolicy;

import java.util.Random;

/**
 * Unit tests for {@link SimulationEngine}.
 * Covers tick mechanics, rule enforcement and policy switching.
 */
class SimulationEngineTest {

    private UrbanGrid        grid;
    private CityState        state;
    private SimulationEngine engine;
    private DefaultBuildingFactory factory;

    @BeforeEach
    void setUp() {
        grid    = new UrbanGrid();
        state   = new CityState();
        factory = new DefaultBuildingFactory();
        // Use a deterministic DisasterManager that never triggers a disaster
        // (nextDouble always returns 1.0, above the combined 0.15 threshold).
        DisasterManager noDisasters = new DisasterManager(new Random() {
            @Override public double nextDouble() { return 1.0; }
        });
        engine  = new SimulationEngine(grid, state, noDisasters);
    }

    @Test
    @DisplayName("Tick increments tick counter")
    void testTickIncrementsCounter() {
        engine.tick();
        engine.tick();
        assertEquals(2, state.getTick());
    }

    @Test
    @DisplayName("Industrial building increases budget and pollution on tick")
    void testIndustrialEffect() {
        Building factory = this.factory.create("industrial", 5, 5);
        grid.place(factory);
        double budgetBefore    = state.getBudget();
        double pollutionBefore = state.getPollution();

        engine.tick();

        // Economic crash disaster (-1000) can outweigh industrial income; skip budget check if it fired
        boolean economicCrashFired = engine.getLastDisasterEvents().stream()
                .anyMatch(e -> e.contains("ECONOMIC CRASH"));
        if (!economicCrashFired) {
            assertTrue(state.getBudget() > budgetBefore, "Budget should increase");
        }
        assertTrue(state.getPollution() > pollutionBefore, "Pollution should increase");
    }

    @Test
    @DisplayName("Park increases happiness and decreases budget on tick")
    void testParkEffect() {
        grid.place(factory.create("park", 3, 3));
        double happinessBefore = state.getHappiness();
        double budgetBefore    = state.getBudget();

        engine.tick();

        assertTrue(state.getHappiness() > happinessBefore, "Happiness should increase");
        assertTrue(state.getBudget()    < budgetBefore,    "Budget should decrease");
    }

    @Test
    @DisplayName("Residential grows faster when powered (power plant nearby)")
    void testResidentialPoweredRule() {
        // Place power plant at (5,5) and residential at (5,7) — within radius 3
        grid.place(factory.create("powerplant",  5, 5));
        grid.place(factory.create("residential", 5, 7));
        engine.tick();
        int populationWithPower = state.getPopulation();

        // Reset and test without power
        grid.clear();
        state.setPopulation(0);
        grid.place(factory.create("residential", 5, 7));
        engine.tick();
        int populationWithoutPower = state.getPopulation();

        assertTrue(populationWithPower > populationWithoutPower,
            "Powered residential should grow faster");
    }

    @Test
    @DisplayName("Switching to IndustrialPolicy increases income from factory")
    void testPolicySwitchIncreasesIncome() {
        grid.place(factory.create("industrial", 5, 5));
        engine.setPolicy(new GreenPolicy());
        engine.tick();
        double greenBudget = state.getBudget() - 1000.0; // net delta

        // Reset and measure with industrial policy
        state.setBudget(1000.0);
        grid.clear();
        grid.place(factory.create("industrial", 5, 5));
        engine.setPolicy(new IndustrialExpansionPolicy());
        engine.tick();
        double industrialBudget = state.getBudget() - 1000.0;

        assertTrue(industrialBudget > greenBudget,
            "Industrial policy should yield more income from factories");
    }

    @Test
    @DisplayName("Empty grid tick does not crash and increments tick")
    void testEmptyGridTick() {
        assertDoesNotThrow(() -> engine.tick());
        assertEquals(1, state.getTick());
    }

    @Test
    @DisplayName("Budget never goes below zero (floored at 0)")
    void testBudgetDebt() {
        state.setBudget(2);  // below park's -3/tick cost
        grid.place(factory.create("park", 0, 0));
        engine.tick();
        assertTrue(state.getBudget() >= 0, "Budget should never go below zero");
    }
}
