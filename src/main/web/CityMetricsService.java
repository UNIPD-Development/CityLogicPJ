package web;

import model.city.CityState;
import observer.CityObserver;
import org.springframework.stereotype.Service;
import ui.CityController;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CityMetricsService implements CityObserver {

    private static final int MAX_HISTORY = 100;
    private final ArrayDeque<TickSnapshot> history = new ArrayDeque<>();

    CityMetricsService(CityController controller) {
        controller.registerObserver(this);
    }

    @Override
    public synchronized void onCityUpdate(CityState state) {
        if (state.getTick() == 0) history.clear();
        if (history.size() >= MAX_HISTORY) history.pollFirst();
        history.addLast(new TickSnapshot(
            state.getTick(),
            round(state.getBudget()),
            state.getPopulation(),
            round(state.getPollution()),
            round(state.getHappiness()),
            round(state.getEnergy()),
            round(state.getCityHealth())
        ));
    }

    public synchronized List<TickSnapshot> getHistory() {
        return new ArrayList<>(history);
    }

    public synchronized Optional<TickSnapshot> getLatest() {
        return Optional.ofNullable(history.peekLast());
    }

    private static double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    public record TickSnapshot(int tick, double budget, int population,
                               double pollution, double happiness,
                               double energy, double cityHealth) {}
}
