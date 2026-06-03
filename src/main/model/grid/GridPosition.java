package model.grid;

public record GridPosition(int row, int col) {

    @Override
    public String toString() {
        return "[" + row + "," + col + "]";
    }
}
