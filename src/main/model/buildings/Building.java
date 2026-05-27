package model.buildings;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import model.city.CityState;
import policy.CityPolicy;

/**
* Abstract base class for all placeable entities on the UrbanGrid.
* Subclasses include residential, industrial, commercial buildings
* and infrastructure elements (power plants, parks, roads).
*
* Jackson @JsonTypeInfo enables polymorphic JSON serialisation so that
* the correct concrete class is restored when loading a saved city.
*/


@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "buildingType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = ResidentialBuilding.class, name = "residential"),
    @JsonSubTypes.Type(value = IndustrialBuilding.class,  name = "industrial"),
    @JsonSubTypes.Type(value = CommercialBuilding.class,  name = "commercial"),
    @JsonSubTypes.Type(value = PowerPlant.class,          name = "powerplant"),
    @JsonSubTypes.Type(value = Park.class,                name = "park"),
    @JsonSubTypes.Type(value = Road.class,                name = "road")
})

public abstract class Building {
    protected int row;
    protected int col;
    protected String name;

    /** Default constructor */
    protected Building() {}

    protected Building(String name, int row, int col) {
        this.name = name;
        this.row  = row;
        this.col  = col;
    }

    // Abstract API 

    public abstract void applyEffect(CityState state, CityPolicy policy);

    @JsonIgnore
    public abstract boolean isPowerSource();

    @JsonIgnore
    public abstract String getDescription();

    @JsonIgnore
    public abstract int getEnergyConsumption();

    @JsonIgnore
    public abstract int getPlacementCost();

    @JsonIgnore
    public double getEnergyProduction() { return 0; }

    // Getters / Setters

    public int getRow()  { return row; }
    public int getCol()  { return col; }
    public String getName() { return name; }

    public void setRow(int row)      { this.row  = row; }
    public void setCol(int col)      { this.col  = col; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return String.format("%s[%d,%d]", name, row, col);
    }
}
