package domain;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Forest {
    private final int height;
    private final int width;
    private final CellState[][] grid;
    private final Set<Position> burningCells;

    public Forest(int height, int width) {
        this.height = height;
        this.width = width;
        this.grid = new CellState[height][width];
        this.burningCells = new HashSet<>();
        initializeForest();
    }

    private void initializeForest() {
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                grid[r][c] = CellState.TREE;
            }
        }
    }

    public void ignite(Position pos) {
        if (isValid(pos) && grid[pos.row()][pos.col()] == CellState.TREE) {
            grid[pos.row()][pos.col()] = CellState.BURNING;
            burningCells.add(pos);
        }
    }

    public void extinguish(Position pos) {
        if (isValid(pos) && grid[pos.row()][pos.col()] == CellState.BURNING) {
            grid[pos.row()][pos.col()] = CellState.ASH;
            burningCells.remove(pos);
        }
    }

    public CellState getState(Position pos) {
        return grid[pos.row()][pos.col()];
    }

    public Set<Position> getBurningCells() {
        return Collections.unmodifiableSet(new HashSet<>(burningCells));
    }

    public int getHeight() { return height; }
    public int getWidth() { return width; }

    private boolean isValid(Position pos) {
        return pos.row() >= 0 && pos.row() < height && pos.col() >= 0 && pos.col() < width;
    }
}
