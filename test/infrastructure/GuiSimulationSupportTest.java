package infrastructure;

import domain.CellState;
import domain.Forest;
import domain.Position;
import domain.SimulationConfig;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GuiSimulationSupportTest {
    @Test
    void validatesTimeStepAndRejectsOutOfRangeValues() {
        assertEquals(250, GuiSimulationSupport.validateTimeStep("250"));
        assertThrows(IllegalArgumentException.class,
                () -> GuiSimulationSupport.validateTimeStep("5"));
        assertThrows(IllegalArgumentException.class,
                () -> GuiSimulationSupport.validateTimeStep("not-a-number"));
    }

    @Test
    void createsAndValidatesGuiConfiguration() {
        SimulationConfig config = GuiSimulationSupport.createConfig(
                "3", "4", "0.25", "0,0;2,3", "");

        assertEquals(3, config.height());
        assertEquals(4, config.width());
        assertEquals(0.25, config.propagationProbability());
        assertEquals(List.of(new Position(0, 0), new Position(2, 3)),
                config.initialFires());
        assertThrows(IllegalArgumentException.class,
                () -> GuiSimulationSupport.createConfig(
                        "2", "2", "1.5", "0,0", ""));
        assertThrows(IllegalArgumentException.class,
                () -> GuiSimulationSupport.createConfig(
                        "2", "2", "0.5", "2,0", ""));
    }

    @Test
    void rendersDistinctColorsForEveryState() {
        assertEquals(new Color(34, 139, 34),
                GuiSimulationSupport.colorFor(CellState.TREE));
        assertEquals(new Color(220, 40, 40),
                GuiSimulationSupport.colorFor(CellState.BURNING));
        assertEquals(new Color(110, 110, 110),
                GuiSimulationSupport.colorFor(CellState.ASH));
    }

    @Test
    void formatsBurnedCellSummary() {
        Forest forest = new Forest(2, 2);
        forest.ignite(new Position(0, 0));
        forest.ignite(new Position(1, 1));
        forest.extinguish(new Position(0, 0));

        assertEquals(1, GuiSimulationSupport.countBurnedCells(forest));
        assertEquals("Bilan : 2 etapes, 1 cases brulees (25.00%)",
                GuiSimulationSupport.formatSummary(2, forest));
    }

    @Test
    void supportsStartPauseResetAndFinishCommands() {
        SimulationControls controls = new SimulationControls();
        controls.start();
        assertEquals(SimulationControls.State.RUNNING, controls.getState());
        controls.pause();
        assertEquals(SimulationControls.State.PAUSED, controls.getState());
        controls.reset();
        assertEquals(SimulationControls.State.READY, controls.getState());
        controls.start();
        controls.finish();
        assertEquals(SimulationControls.State.FINISHED, controls.getState());
    }
}
