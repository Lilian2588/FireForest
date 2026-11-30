package domain;

import java.util.List;

public record SimulationConfig(
        int height,
        int width,
        double propagationProbability,
        List<Position> initialFires,
        Long seed
) {
    public SimulationConfig {
        if (height <= 0 || width <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive");
        }
        if (!Double.isFinite(propagationProbability)
                || propagationProbability < 0
                || propagationProbability > 1) {
            throw new IllegalArgumentException("Probability must be between 0 and 1");
        }
        if (initialFires == null || initialFires.isEmpty()) {
            throw new IllegalArgumentException("Initial fires cannot be empty");
        }
        initialFires = List.copyOf(initialFires);
        for (Position pos : initialFires) {
            if (pos.row() < 0 || pos.row() >= height || pos.col() < 0 || pos.col() >= width) {
                throw new IllegalArgumentException(
                        "Le foyer (" + pos.row() + ", " + pos.col() + ") est hors de la grille.");
            }
        }
    }
}
