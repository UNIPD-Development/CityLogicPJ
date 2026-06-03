package model.grid;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import factory.DefaultBuildingFactory;
import model.buildings.Building;
import model.grid.GridPosition;

class UrbanGridTest {

    private UrbanGrid             grid;
    private DefaultBuildingFactory factory;

    @BeforeEach
    void setUp() {
        grid    = new UrbanGrid();
        factory = new DefaultBuildingFactory();
    }

    // ---- placement ----

    @Test
    @DisplayName("Placed building is accessible via getCell")
    void testPlaceAndGet() {
        Building b = factory.create("park", 2, 3);
        grid.place(b);
        assertFalse(grid.getCell(new GridPosition(2, 3)).isEmpty());
        assertEquals(b, grid.getCell(new GridPosition(2, 3)).getBuilding());
    }

    @Test
    @DisplayName("Placing on an occupied cell throws IllegalArgumentException")
    void testPlaceOnOccupiedThrows() {
        grid.place(factory.create("park", 1, 1));
        assertThrows(IllegalArgumentException.class,
            () -> grid.place(factory.create("road", 1, 1)));
    }

    @Test
    @DisplayName("Out-of-bounds placement throws IllegalArgumentException")
    void testOutOfBoundsPlacementThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> grid.place(factory.create("park", -1, 0)));
        assertThrows(IllegalArgumentException.class,
            () -> grid.place(factory.create("park", 0, UrbanGrid.SIZE)));
    }

    // ---- removal ----

    @Test
    @DisplayName("Remove returns the building and clears the cell")
    void testRemoveClearsCell() {
        Building b = factory.create("road", 5, 5);
        grid.place(b);
        Building removed = grid.remove(new GridPosition(5, 5));
        assertEquals(b, removed);
        assertTrue(grid.getCell(new GridPosition(5, 5)).isEmpty());
    }

    @Test
    @DisplayName("Remove on empty cell returns null without throwing")
    void testRemoveEmptyCellReturnsNull() {
        assertDoesNotThrow(() -> {
            Building removed = grid.remove(new GridPosition(0, 0));
            assertNull(removed);
        });
    }

    // ---- queries ----

    @Test
    @DisplayName("getAllBuildings returns exactly the placed buildings")
    void testGetAllBuildings() {
        grid.place(factory.create("park",       0, 0));
        grid.place(factory.create("road",       1, 1));
        grid.place(factory.create("industrial", 2, 2));
        assertEquals(3, grid.getAllBuildings().size());
    }

    @Test
    @DisplayName("clear empties the entire grid")
    void testClearEmptiesGrid() {
        grid.place(factory.create("park", 0, 0));
        grid.place(factory.create("road", 5, 5));
        grid.clear();
        assertEquals(0, grid.getAllBuildings().size());
    }

    // ---- power source proximity ----

    @Test
    @DisplayName("hasPowerSourceNearby returns true when power plant is within radius")
    void testHasPowerSourceNearby_withinRadius() {
        grid.place(factory.create("powerplant", 5, 5));
        assertTrue(grid.hasPowerSourceNearby(new GridPosition(5, 5), 3), "Same cell should be within radius");
        assertTrue(grid.hasPowerSourceNearby(new GridPosition(5, 8), 3), "3 columns away should be within radius 3");
        assertTrue(grid.hasPowerSourceNearby(new GridPosition(8, 5), 3), "3 rows away should be within radius 3");
        assertTrue(grid.hasPowerSourceNearby(new GridPosition(8, 8), 3), "Diagonal corner at distance 3 should be within radius");
    }

    @Test
    @DisplayName("hasPowerSourceNearby returns false when power plant is outside radius")
    void testHasPowerSourceNearby_outsideRadius() {
        grid.place(factory.create("powerplant", 5, 5));
        assertFalse(grid.hasPowerSourceNearby(new GridPosition(9, 5), 3), "4 rows away should be outside radius 3");
        assertFalse(grid.hasPowerSourceNearby(new GridPosition(0, 0), 3), "Corner at (0,0) should be outside radius from (5,5)");
    }

    @Test
    @DisplayName("hasPowerSourceNearby returns false when no power plant is on the grid")
    void testHasPowerSourceNearby_noPowerPlant() {
        grid.place(factory.create("park", 5, 5));
        assertFalse(grid.hasPowerSourceNearby(new GridPosition(5, 5), 3), "Park is not a power source");
    }

    // ---- Cell tests ----

    @Test
    @DisplayName("Cell is empty right after grid construction")
    void testCellIsEmptyInitially() {
        Cell cell = grid.getCell(new GridPosition(0, 0));
        assertTrue(cell.isEmpty());
        assertNull(cell.getBuilding());
    }

    @Test
    @DisplayName("Cell reports correct row and column")
    void testCellRowCol() {
        Cell cell = grid.getCell(new GridPosition(7, 12));
        assertEquals(7,  cell.getRow());
        assertEquals(12, cell.getCol());
    }

    @Test
    @DisplayName("Cell is not empty after a building is placed on it")
    void testCellIsNotEmptyWithBuilding() {
        Building b = factory.create("park", 3, 3);
        grid.place(b);
        Cell cell = grid.getCell(new GridPosition(3, 3));
        assertFalse(cell.isEmpty());
        assertEquals(b, cell.getBuilding());
    }

    @Test
    @DisplayName("Cell.clear() makes cell empty again")
    void testCellClear() {
        grid.place(factory.create("park", 4, 4));
        Cell cell = grid.getCell(new GridPosition(4, 4));
        cell.clear();
        assertTrue(cell.isEmpty());
        assertNull(cell.getBuilding());
    }
}
