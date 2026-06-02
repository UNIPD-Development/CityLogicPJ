package ui;

import engine.SimulationEngine;
import factory.BuildingFactory;
import factory.DefaultBuildingFactory;
import model.buildings.Building;
import model.city.CityState;
import observer.CityObserver;
import persistence.SaveManager;
import policy.GreenPolicy;
import policy.IndustrialExpansionPolicy;

import javax.swing.*;
import java.io.IOException;

// mediates all interactions between the Swing View -> CityDashboard and the domain model -> SimulationEngine

public class CityController {

    private final SimulationEngine engine;
    private final BuildingFactory  factory;
    private final SaveManager      saveManager;

    private static final String SAVE_FILE = "citylogic.json";

    public CityController(SimulationEngine engine) {
        this.engine      = engine;
        this.factory     = new DefaultBuildingFactory();
        this.saveManager = new SaveManager();
    }

    // Actions called by the View 

    // Advances the simulation by one tick. 
    public void nextTick() {
        engine.tick();
    }

    // Places a building of the given type at (row, col), deducting its cost from budget.
    // During an economic crash the cost is doubled.
    public String placeBuilding(String type, int row, int col) {
        try {
            Building b = factory.create(type, row, col);
            int cost = b.getPlacementCost();
            if (engine.getDisasterManager().isEconomicCrashActive()) cost *= 2;
            if (engine.getState().getBudget() < cost)
                return "budget:" + (int) engine.getState().getBudget() + ":cost:" + cost;
            engine.getGrid().place(b);
            engine.getState().setBudget(engine.getState().getBudget() - cost);
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    // Removes the building at (row, col)
    // Returns the removed building or null
    public Building removeBuilding(int row, int col) {
        return engine.getGrid().remove(row, col);
    }

    // Switches to GreenPolicy 
    public void activateGreenPolicy() {
        engine.setPolicy(new GreenPolicy());
    }

    // Switches to IndustrialExpansionPolicy 
    public void activateIndustrialPolicy() {
        engine.setPolicy(new IndustrialExpansionPolicy());
    }

    // Saves the city to the default JSON file
    public void saveCity(JFrame parent) {
        try {
            saveManager.save(engine, SAVE_FILE);
            JOptionPane.showMessageDialog(parent, "City saved to " + SAVE_FILE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent, "Save failed: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Loads the city from the default JSON file
    public void loadCity(JFrame parent) {
        try {
            saveManager.load(engine, SAVE_FILE);
            engine.notifyObservers();
            JOptionPane.showMessageDialog(parent, "City loaded from " + SAVE_FILE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent, "Load failed: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Resets the simulation to a fresh state
    public void resetGame() {
        engine.reset();
    }

    // Observer registration

    public void registerObserver(CityObserver o) { engine.addObserver(o); }

    // Read-only access for the View 

    public CityState getState()                 { return engine.getState(); }
    public SimulationEngine getEngine()         { return engine; }
    public String getCurrentPolicyName()        { return engine.getPolicy().getName(); }
    public Building getBuildingAt(int r, int c) { return engine.getGrid().getCell(r, c).getBuilding(); }
    public java.util.List<String> getLastDisasterEvents() { return engine.getLastDisasterEvents(); }
    public boolean isFireActive()               { return engine.getDisasterManager().isFireActive(); }
    public boolean isHeatWaveActive()           { return engine.getDisasterManager().isHeatWaveActive(); }
    public boolean isEconomicCrashActive()      { return engine.getDisasterManager().isEconomicCrashActive(); }
    public int getFireTicks()                   { return engine.getDisasterManager().getFireTicks(); }
    public int getHeatWaveTicks()               { return engine.getDisasterManager().getHeatWaveTicks(); }
    public int getEconomicCrashTicks()          { return engine.getDisasterManager().getEconomicCrashTicks(); }
}
