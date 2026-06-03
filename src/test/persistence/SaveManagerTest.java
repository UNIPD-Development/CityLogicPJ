package persistence;

import engine.SimulationEngine;
import model.buildings.Building;
import model.city.CityState;
import model.grid.UrbanGrid;
import factory.DefaultBuildingFactory;
import policy.IndustrialExpansionPolicy;
import org.junit.jupiter.api.*;

import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SaveManager}.
 * Saves a city to a temp file and verifies the loaded state matches.
 */
class SaveManagerTest {

    private static final String TEMP_FILE = "test_save_tmp.json";

    private SimulationEngine engine;
    private SaveManager      saveManager;

    @BeforeEach
    void setUp() {
        engine      = new SimulationEngine(new UrbanGrid(), new CityState());
        saveManager = new SaveManager();
    }

    @AfterEach
    void tearDown() {
        new File(TEMP_FILE).delete(); // cleanup temp file
    }

    @Test
    @DisplayName("Save and load preserves CityState scalar values")
    void testSaveLoadState() throws IOException {
        engine.getState().setBudget(2500);
        engine.getState().setPopulation(120);
        engine.getState().setPollution(35.5);
        engine.getState().setHappiness(72.0);
        engine.getState().setTick(10);

        saveManager.save(engine, TEMP_FILE);

        // Reset state
        CityState newState = engine.getState();
        newState.setBudget(0);
        newState.setPopulation(0);

        saveManager.load(engine, TEMP_FILE);

        assertEquals(2500,  engine.getState().getBudget(),     0.001);
        assertEquals(120,   engine.getState().getPopulation());
        assertEquals(35.5,  engine.getState().getPollution(),  0.001);
        assertEquals(72.0,  engine.getState().getHappiness(),  0.001);
        assertEquals(10,    engine.getState().getTick());
    }

    @Test
    @DisplayName("Save and load preserves buildings on the grid")
    void testSaveLoadBuildings() throws IOException {
        DefaultBuildingFactory f = new DefaultBuildingFactory();
        engine.getGrid().place(f.create("industrial",  3, 4));
        engine.getGrid().place(f.create("powerplant",  1, 1));

        saveManager.save(engine, TEMP_FILE);
        engine.getGrid().clear();
        saveManager.load(engine, TEMP_FILE);

        Building b1 = engine.getGrid().getCell(new model.grid.GridPosition(3, 4)).getBuilding();
        Building b2 = engine.getGrid().getCell(new model.grid.GridPosition(1, 1)).getBuilding();

        assertNotNull(b1, "Industrial building should be restored");
        assertNotNull(b2, "PowerPlant should be restored");
        assertEquals("Industrial", b1.getName());
        assertEquals("PowerPlant", b2.getName());
    }

    @Test
    @DisplayName("Save and load preserves active policy")
    void testSaveLoadPolicy() throws IOException {
        engine.setPolicy(new IndustrialExpansionPolicy());
        saveManager.save(engine, TEMP_FILE);
        engine.setPolicy(new policy.GreenPolicy());
        saveManager.load(engine, TEMP_FILE);

        assertEquals("IndustrialExpansionPolicy", engine.getPolicy().getName());
    }

    @Test
    @DisplayName("Load from non-existent file throws IOException")
    void testLoadMissingFile() {
        assertThrows(IOException.class,
            () -> saveManager.load(engine, "nonexistent_file_xyz.json"));
    }
}
