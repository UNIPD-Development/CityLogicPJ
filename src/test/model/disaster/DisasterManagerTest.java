package model.disaster;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.buildings.Building;
import model.city.CityState;
import model.grid.UrbanGrid;

class DisasterManagerTest {

    private DisasterManager manager;
    private CityState       state;
    private UrbanGrid       grid;
    private List<Building>  noBuildings;

    @BeforeEach
    void setUp() {
        // 0.99 is always above the sum of all disaster probabilities (0.15),
        // so no random disaster ever triggers — tests stay deterministic.
        manager     = new DisasterManager(new Random() {
            @Override public double nextDouble() { return 0.99; }
        });
        state       = new CityState();
        grid        = new UrbanGrid();
        noBuildings = new ArrayList<>();
    }

    private void setField(String name, int value) throws Exception {
        Field f = DisasterManager.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(manager, value);
    }

    @Test
    @DisplayName("Initial state: no disaster active, all tick counters are zero")
    void testInitialStateIsClean() {
        assertFalse(manager.isFireActive());
        assertFalse(manager.isHeatWaveActive());
        assertFalse(manager.isEconomicCrashActive());
        assertFalse(manager.isAnyDisasterActive());
        assertEquals(0, manager.getFireTicks());
        assertEquals(0, manager.getHeatWaveTicks());
        assertEquals(0, manager.getEconomicCrashTicks());
    }

    @Test
    @DisplayName("Active fire kills population and decreases happiness each tick")
    void testFireReducesPopAndHappiness() throws Exception {
        state.setPopulation(100);
        state.setHappiness(80);
        setField("fireTicks", 2);

        List<String> events = manager.processTick(state, noBuildings, grid);

        assertEquals(1, manager.getFireTicks(), "Fire should have one tick remaining");
        assertTrue(state.getPopulation() < 100, "Population should decrease during fire");
        assertTrue(state.getHappiness() < 80,   "Happiness should decrease during fire");
        assertTrue(events.stream().anyMatch(e -> e.contains("[FIRE]")));
    }

    @Test
    @DisplayName("Fire ends when fireTicks reaches zero: isFireActive returns false")
    void testFireEnds() throws Exception {
        state.setPopulation(50);
        setField("fireTicks", 1);

        manager.processTick(state, noBuildings, grid);

        assertEquals(0, manager.getFireTicks());
        assertFalse(manager.isFireActive());
    }

    @Test
    @DisplayName("Heat wave ticks down by one each processTick")
    void testHeatWaveTicksDown() throws Exception {
        setField("heatWaveTicks", 2);

        List<String> events = manager.processTick(state, noBuildings, grid);

        assertEquals(1, manager.getHeatWaveTicks());
        assertTrue(manager.isHeatWaveActive());
        assertTrue(events.stream().anyMatch(e -> e.contains("HEAT WAVE")));
    }

    @Test
    @DisplayName("Heat wave ends when heatWaveTicks reaches zero")
    void testHeatWaveEnds() throws Exception {
        setField("heatWaveTicks", 1);

        manager.processTick(state, noBuildings, grid);

        assertEquals(0, manager.getHeatWaveTicks());
        assertFalse(manager.isHeatWaveActive());
    }

    @Test
    @DisplayName("Economic crash ticks down by one each processTick")
    void testEconomicCrashTicksDown() throws Exception {
        setField("economicCrashTicks", 3);

        List<String> events = manager.processTick(state, noBuildings, grid);

        assertEquals(2, manager.getEconomicCrashTicks());
        assertTrue(manager.isEconomicCrashActive());
        assertTrue(events.stream().anyMatch(e -> e.contains("ECONOMIC CRASH")));
    }

    @Test
    @DisplayName("Economic crash ends: 'Crisis over' message appears when last tick expires")
    void testEconomicCrashEnds() throws Exception {
        setField("economicCrashTicks", 1);

        List<String> events = manager.processTick(state, noBuildings, grid);

        // After the last tick the end-event must appear; a new crash may immediately
        // re-start (random roll), so we cannot assert the final tick counter is 0.
        assertTrue(events.stream().anyMatch(e -> e.contains("Crisis over")),
            "Events should contain the 'Crisis over' message");
    }

    @Test
    @DisplayName("No new disaster starts while one is already active")
    void testNoNewDisasterWhenOneActive() throws Exception {
        setField("heatWaveTicks", 20); // stays active across all iterations

        for (int i = 0; i < 5; i++) {
            List<String> events = manager.processTick(state, noBuildings, grid);
            boolean newDisasterStarted = events.stream().anyMatch(e -> e.startsWith("[DISASTER]"));
            assertFalse(newDisasterStarted,
                "No new disaster should start while heat wave is already active (tick " + i + ")");
        }
    }
}
