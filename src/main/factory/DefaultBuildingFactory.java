package factory;

import model.buildings.*;


//Maps type strings to concrete building classes. The engine neverreferences specific building constructors directly 

public class DefaultBuildingFactory implements BuildingFactory {

    @Override
    public Building create(String type, int row, int col) {
        return switch (type.toLowerCase()) {
            case "residential" -> new ResidentialBuilding(row, col);
            case "industrial"  -> new IndustrialBuilding(row, col);
            case "commercial"  -> new CommercialBuilding(row, col);
            case "powerplant"  -> new PowerPlant(row, col);
            case "park"        -> new Park(row, col);
            case "road"        -> new Road(row, col);
            default -> throw new IllegalArgumentException("Unknown building type: " + type);
        };
    }
}
