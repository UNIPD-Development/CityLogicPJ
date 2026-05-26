import engine.SimulationEngine;
import model.city.CityState;
import model.grid.UrbanGrid;
import observer.StatusLogger;
import ui.CityController;
import ui.CityDashboard;

import javax.swing.*;


public class Main {

    public static void main(String[] args) {
        // Domain model
        UrbanGrid grid  = new UrbanGrid();
        CityState state = new CityState();

        // Simulation engine
        SimulationEngine engine = new SimulationEngine(grid, state);

        // Console logger observer 
        engine.addObserver(new StatusLogger());

        // MVC Controller
        CityController controller = new CityController(engine);

        // Launch Swing UI on EDT
        SwingUtilities.invokeLater(() -> new CityDashboard(controller));
    }
}