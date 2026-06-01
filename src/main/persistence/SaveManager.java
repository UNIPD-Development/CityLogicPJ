package persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import engine.SimulationEngine;
import model.buildings.Building;
import model.city.CityState;
import model.grid.UrbanGrid;
import policy.CityPolicy;
import policy.GreenPolicy;
import policy.IndustrialExpansionPolicy;

import java.io.File;
import java.io.IOException;
public class SaveManager {

    private final ObjectMapper mapper;

    public SaveManager() {
        mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT); // pretty-print JSON
    }

    // Save
   
    public void save(SimulationEngine engine, String filePath) throws IOException {
        CityState live = engine.getState();

        CityState toSerialize = new CityState();
        toSerialize.setBudget(live.getBudget());
        toSerialize.setPopulation(live.getPopulation());
        toSerialize.setPollution(live.getPollution());
        toSerialize.setHappiness(live.getHappiness());
        toSerialize.setEnergy(live.getEnergy());
        toSerialize.setTick(live.getTick());
        toSerialize.setPolicyName(engine.getPolicy().getName());
        toSerialize.setBuildings(engine.getGrid().getAllBuildings());

        mapper.writeValue(new File(filePath), toSerialize);
        System.out.println("[SAVE] City saved to " + filePath);
    }

    // Load 

    public void load(SimulationEngine engine, String filePath) throws IOException {
        CityState snapshot = mapper.readValue(new File(filePath), CityState.class);

        CityState state = engine.getState();
        state.setBudget(snapshot.getBudget());
        state.setPopulation(snapshot.getPopulation());
        state.setPollution(snapshot.getPollution());
        state.setHappiness(snapshot.getHappiness());
        state.setEnergy(snapshot.getEnergy());
        state.setTick(snapshot.getTick());

        UrbanGrid grid = engine.getGrid();
        grid.clear();
        if (snapshot.getBuildings() != null) {
            for (Building b : snapshot.getBuildings()) {
                grid.place(b);
            }
        }

        CityPolicy policy = resolvePolicy(snapshot.getPolicyName());
        engine.setPolicy(policy);

        System.out.println("[LOAD] City loaded from " + filePath);
    }

    // Helper method for policy reconstruction

    private CityPolicy resolvePolicy(String name) {
        return switch (name != null ? name : "") {
            case "IndustrialExpansionPolicy" -> new IndustrialExpansionPolicy();
            case "GreenPolicy"               -> new GreenPolicy();
            default -> {
                System.err.println("[LOAD] Unknown policy '" + name + "', defaulting to GreenPolicy.");
                yield new GreenPolicy();
            }
        };
    }
}


