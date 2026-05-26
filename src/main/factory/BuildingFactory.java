package factory;

import model.buildings.Building;

//Factory Pattern – BuildingFactory interface.

//  (The SimulationEngine and UI layer use this interface to create buildings without knowing the concrete class hierarchy. Swapping the factory implementation (e.g. for testing) requires zero changes to callers.)
 
public interface BuildingFactory {

    Building create(String type, int row, int col);
}
