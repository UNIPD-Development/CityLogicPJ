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
        int r = building.getRow();
        int c = building.getCol();
        validateBounds(r, c); // check if the row and column are inside the grid 
        if (!cells[r][c].isEmpty())
            throw new IllegalArgumentException("Cell [" + r + "," + c + "] is already occupied.");
        cells[r][c].setBuilding(building);
    }

    public Building remove(int row, int col) {
        validateBounds(row, col);
        Building b = cells[row][col].getBuilding();
        cells[row][col].clear();
        return b;
    }

    // Get Methods

    public Cell getCell(int row, int col) {
        validateBounds(row, col);
        return cells[row][col];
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
    public boolean hasPowerSourceNearby(int row, int col, int radius) {
        for (int dr = -radius; dr <= radius; dr++) {
            for (int dc = -radius; dc <= radius; dc++) {
                int nr = row + dr;
                int nc = col + dc;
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
    private void validateBounds(int r, int c) {
        if (r < 0 || r >= SIZE || c < 0 || c >= SIZE)
            throw new IllegalArgumentException("Position [" + r + "," + c + "] out of grid bounds.");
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
