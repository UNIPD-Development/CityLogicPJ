package model.disaster;

import model.buildings.Building;
import model.city.CityState;
import model.grid.GridPosition;
import model.grid.UrbanGrid;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DisasterManager {

    private static final double HEAT_WAVE_PROB      = 0.05;
    private static final double FIRE_PROB           = 0.05;
    private static final double ECONOMIC_CRASH_PROB = 0.05;

    private static final int HEAT_WAVE_DURATION      = 2;
    private static final int ECONOMIC_CRASH_DURATION = 3;
    private static final int FIRE_DURATION            = 1;

    private volatile int heatWaveTicks      = 0;
    private volatile int economicCrashTicks = 0;
    private volatile int fireTicks          = 0;

    private final Random random;

    public DisasterManager()            { this.random = new Random(); }
    public DisasterManager(Random rng)  { this.random = rng; }

    public List<String> processTick(CityState state, List<Building> buildings, UrbanGrid grid) {
        List<String> events = new ArrayList<>();

        // Tick down active fire
        if (fireTicks > 0) {
            fireTicks--;
            int pop = state.getPopulation();
            if (pop > 0) {
                int killed = Math.max(1, (int)(pop * 0.05));
                state.setPopulation(Math.max(0, pop - killed));
                state.setHappiness(Math.max(0, state.getHappiness() - 5));
                events.add("[FIRE] Still burning! -" + killed + " pop, -5 happiness"
                    + (fireTicks > 0 ? " (" + fireTicks + " ticks left)" : " (extinguished)"));
            }
        }

        // Tick down active heat wave
        if (heatWaveTicks > 0) {
            heatWaveTicks--;
            String suffix = heatWaveTicks > 0 ? " (" + heatWaveTicks + " ticks left)" : " (ended)";
            events.add("[HEAT WAVE] Consumption x2, PowerPlant output halved" + suffix);
        }

        // Tick down active economic crash
        if (economicCrashTicks > 0) {
            economicCrashTicks--;
            if (economicCrashTicks > 0)
                events.add("[ECONOMIC CRASH] Building costs x2 (" + economicCrashTicks + " ticks left)");
            else
                events.add("[ECONOMIC CRASH] Crisis over — building costs back to normal");
        }

        // Roll for a new disaster only when none is currently active
        if (!isAnyDisasterActive()) {
            double roll = random.nextDouble();
            if (roll < FIRE_PROB) {
                fireTicks = FIRE_DURATION;
                int pop = state.getPopulation();
                if (pop > 0) {
                    int killed = Math.max(1, (int)(pop * (0.10 + random.nextDouble() * 0.20)));
                    state.setPopulation(Math.max(0, pop - killed));
                    state.setHappiness(Math.max(0, state.getHappiness() - 15));
                    events.add("[DISASTER] FIRE! -" + killed + " pop, -15 happiness! Burns for " + FIRE_DURATION + " ticks!");
                }
                if (!buildings.isEmpty()) {
                    Building burned = buildings.get(random.nextInt(buildings.size()));
                    grid.remove(new GridPosition(burned.getRow(), burned.getCol()));
                    events.add("[FIRE] " + burned.getName() + " at [" + burned.getRow() + "," + burned.getCol() + "] destroyed!");
                }
            } else if (roll < FIRE_PROB + HEAT_WAVE_PROB) {
                heatWaveTicks = HEAT_WAVE_DURATION;
                events.add("[DISASTER] HEAT WAVE! Consumption x2, PowerPlant output halved for " + HEAT_WAVE_DURATION + " ticks!");
            } else if (roll < FIRE_PROB + HEAT_WAVE_PROB + ECONOMIC_CRASH_PROB) {
                economicCrashTicks = ECONOMIC_CRASH_DURATION;
                state.setBudget(state.getBudget() - 1000);
                events.add("[DISASTER] ECONOMIC CRASH! -1000 budget, building costs x2 for " + ECONOMIC_CRASH_DURATION + " ticks!");
            }
        }

        return events;
    }

    public void reset() {
        fireTicks          = 0;
        heatWaveTicks      = 0;
        economicCrashTicks = 0;
    }

    public boolean isFireActive()          { return fireTicks > 0; }
    public boolean isHeatWaveActive()      { return heatWaveTicks > 0; }
    public boolean isEconomicCrashActive() { return economicCrashTicks > 0; }
    public boolean isAnyDisasterActive()   { return fireTicks > 0 || heatWaveTicks > 0 || economicCrashTicks > 0; }
    public int getFireTicks()              { return fireTicks; }
    public int getHeatWaveTicks()          { return heatWaveTicks; }
    public int getEconomicCrashTicks()     { return economicCrashTicks; }
}
