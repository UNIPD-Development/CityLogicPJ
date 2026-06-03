package ui;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Field;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import engine.SimulationEngine;
import model.buildings.Building;
import model.city.CityState;
import model.disaster.DisasterManager;
import model.grid.GridPosition;
import model.grid.UrbanGrid;

class CityControllerTest {

    private SimulationEngine engine;
    private CityController   controller;
    private CityState        state;

    @BeforeEach
    void setUp() {
        UrbanGrid grid = new UrbanGrid();
        state      = new CityState();
        engine     = new SimulationEngine(grid, state);
        controller = new CityController(engine);
    }

    private void setDisasterField(String name, int value) throws Exception {
        Field f = DisasterManager.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(engine.getDisasterManager(), value);
    }

    // ---- placeBuilding ----

    @Test
    @DisplayName("placeBuilding succeeds: deducts placement cost from budget")
    void testPlaceBuilding_success() {
        state.setBudget(5000);
        assertDoesNotThrow(() -> controller.placeBuilding("park", new GridPosition(0, 0)));
        assertEquals(4900, state.getBudget(), 0.01);
        assertNotNull(controller.getBuildingAt(new GridPosition(0, 0)));
    }

    @Test
    @DisplayName("placeBuilding throws InsufficientBudgetException when budget is too low")
    void testPlaceBuilding_insufficientBudget() {
        state.setBudget(10); // park costs 100
        InsufficientBudgetException ex = assertThrows(
            InsufficientBudgetException.class,
            () -> controller.placeBuilding("park", new GridPosition(1, 1))
        );
        assertEquals(10, ex.getBudget());
        assertEquals(100, ex.getCost());
        assertNull(controller.getBuildingAt(new GridPosition(1, 1)), "Building must not be placed");
    }

    @Test
    @DisplayName("placeBuilding throws IllegalArgumentException when cell is already occupied")
    void testPlaceBuilding_occupiedCell() {
        state.setBudget(5000);
        controller.placeBuilding("park", new GridPosition(2, 2));
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> controller.placeBuilding("road", new GridPosition(2, 2))
        );
        assertTrue(ex.getMessage().contains("occupied"), "Error message should mention 'occupied'");
    }

    @Test
    @DisplayName("placeBuilding doubles cost during economic crash and succeeds when budget is enough")
    void testPlaceBuilding_economicCrashDoublesCost() throws Exception {
        state.setBudget(5000);
        setDisasterField("economicCrashTicks", 3);
        assertDoesNotThrow(() -> controller.placeBuilding("park", new GridPosition(3, 3)));
        assertEquals(4800, state.getBudget(), 0.01, "Should deduct doubled cost (200)");
    }

    @Test
    @DisplayName("placeBuilding throws InsufficientBudgetException when budget insufficient for doubled crash cost")
    void testPlaceBuilding_economicCrashInsufficientBudget() throws Exception {
        state.setBudget(150); // park normal = 100, doubled = 200 → not enough
        setDisasterField("economicCrashTicks", 3);
        InsufficientBudgetException ex = assertThrows(
            InsufficientBudgetException.class,
            () -> controller.placeBuilding("park", new GridPosition(4, 4))
        );
        assertEquals(150, ex.getBudget());
        assertEquals(200, ex.getCost());
        assertNull(controller.getBuildingAt(new GridPosition(4, 4)), "Building must not be placed");
    }

    // ---- removeBuilding ----

    @Test
    @DisplayName("removeBuilding removes the building from the grid and returns it")
    void testRemoveBuilding() {
        state.setBudget(5000);
        controller.placeBuilding("road", new GridPosition(5, 5));
        assertNotNull(controller.getBuildingAt(new GridPosition(5, 5)));

        Building removed = controller.removeBuilding(new GridPosition(5, 5));

        assertNotNull(removed);
        assertNull(controller.getBuildingAt(new GridPosition(5, 5)), "Cell should be empty after removal");
    }

    // ---- policy ----

    @Test
    @DisplayName("activateGreenPolicy switches policy to GreenPolicy")
    void testActivateGreenPolicy() {
        controller.activateIndustrialPolicy();
        controller.activateGreenPolicy();
        assertEquals("GreenPolicy", controller.getCurrentPolicyName());
    }

    @Test
    @DisplayName("activateIndustrialPolicy switches policy to IndustrialExpansionPolicy")
    void testActivateIndustrialPolicy() {
        controller.activateIndustrialPolicy();
        assertEquals("IndustrialExpansionPolicy", controller.getCurrentPolicyName());
    }

    // ---- tick ----

    @Test
    @DisplayName("nextTick increments the simulation tick counter")
    void testNextTick_incrementsTick() {
        controller.nextTick();
        controller.nextTick();
        assertEquals(2, controller.getState().getTick());
    }

    // ---- disaster state ----

    @Test
    @DisplayName("isEconomicCrashActive reflects DisasterManager state")
    void testIsEconomicCrashActive() throws Exception {
        assertFalse(controller.isEconomicCrashActive(), "Should be inactive initially");
        setDisasterField("economicCrashTicks", 2);
        assertTrue(controller.isEconomicCrashActive(), "Should be active after setting ticks");
    }
}
