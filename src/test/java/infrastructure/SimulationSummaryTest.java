package infrastructure;

import domain.Forest;
import domain.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SimulationSummaryTest {
    @Test
    void formatsBurnedCellStatistics() {
        Forest forest = new Forest(2, 2);
        forest.ignite(new Position(0, 0));
        forest.ignite(new Position(1, 1));
        forest.extinguish(new Position(0, 0));

        assertEquals(1, SimulationSummary.countBurnedCells(forest));
        assertEquals("Bilan : 2 etapes, 1 cases brulees (25.00%)",
                SimulationSummary.format(2, forest));
    }
}
