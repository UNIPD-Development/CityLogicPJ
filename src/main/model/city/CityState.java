package model.city;

import com.fasterxml.jackson.annotation.JsonIgnore;
import model.buildings.Building;
import observer.CityObserver;

import java.util.ArrayList;
import java.util.List;


public class CityState {

    private volatile double budget;
    private volatile int    population;
    private volatile double pollution;
    private volatile double happiness;
    private volatile double energy;
    private volatile int    tick;
    private volatile String         policyName;
    private volatile List<Building> buildings = new ArrayList<>();


    @JsonIgnore
    private List<CityObserver> observers = new ArrayList<>();

    // Constructors 

    /** Default constructor */
    public CityState() {
        this.budget     = 1000.0;
        this.population = 0;
        this.pollution  = 0.0;
        this.happiness  = 50.0;
        this.tick       = 0;
    }

    // Observer Pattern 

    public void addObserver(CityObserver o)    { observers.add(o); }
    public void removeObserver(CityObserver o) { observers.remove(o); }

    public void notifyObservers() {
        for (CityObserver o : observers) o.onCityUpdate(this);
    }


    // Helper method to maintain values within valid bounds

    private double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }

    // Getters / Setters

    public double getBudget()     { return budget; }
    public int    getPopulation() { return population; }
    public double getPollution()  { return pollution; }
    public double getHappiness()  { return happiness; }
    public double getEnergy()     { return energy; }
    public int    getTick()       { return tick; }

    public void setBudget(double budget)        { this.budget     = Math.max(0, budget); }
    public void setPopulation(int population)   { this.population = Math.max(0, population); }
    public void setPollution(double pollution)  { this.pollution  = clamp(pollution, 0, 100); }
    public void setHappiness(double happiness)  { this.happiness  = clamp(happiness, 0, 100); }
    public void setEnergy(double energy)        { this.energy     = Math.max(0, energy); }
    public void setTick(int tick)               { this.tick       = tick; }
    public void setPolicyName(String v)         { this.policyName = v; }
    public void setBuildings(List<Building> v)  { this.buildings  = v; }

    public String         getPolicyName() { return policyName; }
    public List<Building> getBuildings()  { return buildings; }

    public void incrementTick() { this.tick++; }

    public void reset() {
        this.budget     = 1000.0;
        this.population = 0;
        this.pollution  = 0.0;
        this.happiness  = 50.0;
        this.energy     = 0.0;
        this.tick       = 0;
        this.buildings  = new ArrayList<>();
    }

    @JsonIgnore // Excluded from JSON persistence

    // method to calculate the health based on pollution and budget
    public double getCityHealth() {
        double budgetScore = Math.min(50, Math.max(0, budget / 20.0));
        return (happiness + (100 - pollution) + budgetScore) / 3.0;
    }

    @Override
    public String toString() {
        return String.format(
            "Tick %d | Budget: %.1f | Pop: %d | Poll: %.1f | Hap: %.1f | Energy: %.1f | Health: %.1f",
            tick, budget, population, pollution, happiness, energy, getCityHealth()
        );
    }
}
