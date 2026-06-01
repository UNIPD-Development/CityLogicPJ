package factory;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.buildings.Building;
import model.buildings.CommercialBuilding;
import model.buildings.IndustrialBuilding;
import model.buildings.Park;
import model.buildings.PowerPlant;
import model.buildings.ResidentialBuilding;
import model.buildings.Road;

/**
 * Unit tests for {@link DefaultBuildingFactory}.
 * Validates correct class instantiation and position assignment.
 */
class BuildingFactoryTest {

    private BuildingFactory factory;

    @BeforeEach
    void setUp() { factory = new DefaultBuildingFactory(); }

    @Test @DisplayName("Creates ResidentialBuilding")
    void testResidential() {
        Building b = factory.create("residential", 2, 3);
        assertInstanceOf(ResidentialBuilding.class, b);
        assertEquals(2, b.getRow());
        assertEquals(3, b.getCol());
    }

    @Test @DisplayName("Creates IndustrialBuilding")
    void testIndustrial() {
        assertInstanceOf(IndustrialBuilding.class, factory.create("industrial", 0, 0));
    }

    @Test @DisplayName("Creates CommercialBuilding")
    void testCommercial() {
        assertInstanceOf(CommercialBuilding.class, factory.create("commercial", 0, 0));
    }

    @Test @DisplayName("Creates PowerPlant")
    void testPowerPlant() {
        Building b = factory.create("powerplant", 1, 1);
        assertInstanceOf(PowerPlant.class, b);
        assertTrue(b.isPowerSource());
    }

    @Test @DisplayName("Creates Park")
    void testPark() {
        assertInstanceOf(Park.class, factory.create("park", 0, 0));
    }

    @Test @DisplayName("Creates Road")
    void testRoad() {
        assertInstanceOf(Road.class, factory.create("road", 0, 0));
    }

    @Test @DisplayName("Throws on unknown type")
    void testUnknownType() {
        assertThrows(IllegalArgumentException.class,
            () -> factory.create("spaceship", 0, 0));
    }

    @Test @DisplayName("Type matching is case-insensitive")
    void testCaseInsensitive() {
        assertDoesNotThrow(() -> factory.create("RESIDENTIAL", 0, 0));
        assertDoesNotThrow(() -> factory.create("Industrial",  0, 0));
    }
}




