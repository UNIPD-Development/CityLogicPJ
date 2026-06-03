package model.grid;

import model.buildings.Building;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages random city disasters and temporary global events.
 */

/**
 * Represents the logical city grid.
 * Responsibilities:
 * - Place and remove buildings
 * - Query placed buildings
 * - Detect nearby power sources
 */

public class UrbanGrid {

    public static final int SIZE = 20;

    private final Cell[][] cells;

    public UrbanGrid() {
        cells = new Cell[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                cells[r][c] = new Cell(r, c);
    }

    // Placement
    public void place(Building building) {
        GridPosition pos = new GridPosition(building.getRow(), building.getCol());
        validateBounds(pos);
        if (!cells[pos.row()][pos.col()].isEmpty())
            throw new IllegalArgumentException("Cell " + pos + " is already occupied.");
        cells[pos.row()][pos.col()].setBuilding(building);
    }

    public Building remove(GridPosition pos) {
        validateBounds(pos);
        Building b = cells[pos.row()][pos.col()].getBuilding();
        cells[pos.row()][pos.col()].clear();
        return b;
    }

    // Get Methods

    public Cell getCell(GridPosition pos) {
        validateBounds(pos);
        return cells[pos.row()][pos.col()];
    }

    public List<Building> getAllBuildings() {
        List<Building> result = new ArrayList<>();
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                if (!cells[r][c].isEmpty())
                    result.add(cells[r][c].getBuilding());
        return result;
    }

   // check if the power source is near
    public boolean hasPowerSourceNearby(GridPosition pos, int radius) {
        for (int dr = -radius; dr <= radius; dr++) {
            for (int dc = -radius; dc <= radius; dc++) {
                int nr = pos.row() + dr;
                int nc = pos.col() + dc;
                if (nr < 0 || nr >= SIZE || nc < 0 || nc >= SIZE) continue;
                Building b = cells[nr][nc].getBuilding();
                if (b != null && b.isPowerSource()) return true;
            }
        }
        return false;
    }

   // Reset all grid cells
    public void clear() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                cells[r][c].clear();
    }

    // Helpers functions
    private void validateBounds(GridPosition pos) {
        if (pos.row() < 0 || pos.row() >= SIZE || pos.col() < 0 || pos.col() >= SIZE)
            throw new IllegalArgumentException("Position " + pos + " out of grid bounds.");
    }

    // Prints an ASCII representation of the grid to stdout [DEBUG]
    public void printAscii() {
        System.out.println("  " + "0123456789".repeat(2));
        for (int r = 0; r < SIZE; r++) {
            System.out.printf("%2d", r);
            for (int c = 0; c < SIZE; c++) {
                Building b = cells[r][c].getBuilding();
                if (b == null) System.out.print(".");
                else           System.out.print(b.getName().charAt(0));
            }
            System.out.println();
        }
    }

    public Cell[][] getCells() { return cells; }
}
