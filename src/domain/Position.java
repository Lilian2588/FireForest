package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record Position(int row, int col) {
    public List<Position> neighbors(int height, int width) {
        List<Position> neighbors = new ArrayList<>();
        if (row > 0) neighbors.add(new Position(row - 1, col));
        if (row < height - 1) neighbors.add(new Position(row + 1, col));
        if (col > 0) neighbors.add(new Position(row, col - 1));
        if (col < width - 1) neighbors.add(new Position(row, col + 1));
        return neighbors;
    }
}
