package observer;

import model.city.CityState;

/**
 * Console-based observer that logs the city state to stdout after every tick.
 * Demonstrates the Observer Pattern: fully decoupled from the engine 
 */


<<<<<<< HEAD
=======

>>>>>>> 2d6b3765ad85110387a982b95cb803483a28533c
public class StatusLogger implements CityObserver {

    @Override
    public void onCityUpdate(CityState state) {
        System.out.println("[LOG] " + state);
    }
}