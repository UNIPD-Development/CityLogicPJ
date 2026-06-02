package observer;

import model.city.CityState;

/**
CityObserver interface.
Any component interested in city state changes (dashboard, logger,
external analytics)
*/

<<<<<<< HEAD

=======
>>>>>>> 2d6b3765ad85110387a982b95cb803483a28533c
public interface CityObserver {

    void onCityUpdate(CityState state);
}
