package web;

import model.buildings.Building;
import model.city.CityState;
import org.springframework.web.bind.annotation.*;
import ui.CityController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CityApiController {

    private final CityController controller;
    private final CityMetricsService metrics;

    CityApiController(CityController controller, CityMetricsService metrics) {
        this.controller = controller;
        this.metrics = metrics;
    }

    @GetMapping("/state")
    public Map<String, Object> getState() {
        CityState s = controller.getState();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("tick", s.getTick());
        m.put("budget", round(s.getBudget()));
        m.put("population", s.getPopulation());
        m.put("pollution", round(s.getPollution()));
        m.put("happiness", round(s.getHappiness()));
        m.put("energy", round(s.getEnergy()));
        m.put("cityHealth", round(s.getCityHealth()));
        m.put("policy", controller.getCurrentPolicyName());
        m.put("fireActive", controller.isFireActive());
        m.put("heatWaveActive", controller.isHeatWaveActive());
        m.put("economicCrashActive", controller.isEconomicCrashActive());
        return m;
    }

    @GetMapping("/history")
    public List<CityMetricsService.TickSnapshot> getHistory() {
        return metrics.getHistory();
    }

    private static double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
