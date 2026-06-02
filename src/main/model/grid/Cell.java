package model.grid;

import model.buildings.Building;

/**
 * Represents a single cell in the urban grid.
 */

public class Cell {

    private int row;
    private int col;
    private Building building; // null when the cell is empty

    //constructors
    public Cell() {}

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }


    public boolean isEmpty()          { return building == null; }
    public Building getBuilding()     { return building; }
    public void setBuilding(Building b){ this.building = b; }
    public void clear()               { this.building = null; }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public void setRow(int row) { this.row = row; }
    public void setCol(int col) { this.col = col; }

    @Override
    public String toString() {
        return building == null ? "[ ]" : "[" + building.getName().charAt(0) + "]";
    }
}
