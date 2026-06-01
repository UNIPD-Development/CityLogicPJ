package observer;

import model.city.CityState;

/**
 * Console-based observer that logs the city state to stdout after every tick.
 * Demonstrates the Observer Pattern: fully decoupled from the engine 
 */



public class StatusLogger implements CityObserver {

    @Override
    public void onCityUpdate(CityState state) {
        System.out.println("[LOG] " + state);
    }
}