import engine.SimulationEngine;
import model.city.CityState;
import model.grid.UrbanGrid;
import observer.StatusLogger;
import ui.CityController;
import ui.CityDashboard;
import web.WebConfig;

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

        // Start Spring Boot web dashboard (non-blocking, runs on port 8080)
        WebConfig.launch(controller, args);

        // Launch Swing UI on EDT
        SwingUtilities.invokeLater(() -> new CityDashboard(controller));
    }
}