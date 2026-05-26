package observer;

import model.city.CityState;

/**
CityObserver interface.
Any component interested in city state changes (dashboard, logger,
external analytics)
*/

// commento per developer : bisogna aggiungerlo in SimulationEngine
public interface CityObserver {

    void onCityUpdate(CityState state);
}
