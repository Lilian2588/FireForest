package infrastructure;

import domain.CellState;
import domain.Forest;
import domain.Position;

import java.util.Locale;

public final class SimulationSummary {
    private SimulationSummary() {
    }

    public static int countBurnedCells(Forest forest) {
        int count = 0;
        for (int row = 0; row < forest.getHeight(); row++) {
            for (int col = 0; col < forest.getWidth(); col++) {
                if (forest.getState(new Position(row, col)) == CellState.ASH) {
                    count++;
                }
            }
        }
        return count;
    }

    public static String format(int steps, Forest forest) {
        int burntCells = countBurnedCells(forest);
        int totalCells = forest.getHeight() * forest.getWidth();
        double percentage = totalCells == 0 ? 0 : burntCells * 100.0 / totalCells;
        return String.format(Locale.ROOT,
                "Bilan : %d etapes, %d cases brulees (%.2f%%)",
                steps, burntCells, percentage);
    }
}
