package infrastructure;

import domain.CellState;
import domain.Position;
import domain.SimulationConfig;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    void validatesMonteCarloExperimentParameters() {
        assertEquals(1000,
                MonteCarloExperiment.validateExperimentCount("1000"));
        assertEquals(11,
                MonteCarloExperiment.validateProbabilityPoints("11"));
        assertThrows(IllegalArgumentException.class,
                () -> MonteCarloExperiment.validateExperimentCount("0"));
        assertThrows(IllegalArgumentException.class,
                () -> MonteCarloExperiment.validateProbabilityPoints("1"));
    }

    @Test
    void runsMonteCarloExperimentsForEveryProbabilityPoint() {
        SimulationConfig config = new SimulationConfig(
                2, 2, 0.5, List.of(new Position(0, 0)), 123L);

        List<MonteCarloExperiment.Result> results =
                MonteCarloExperiment.run(config, 20, 3);

        assertEquals(3, results.size());
        assertEquals(0.0, results.get(0).probability());
        assertEquals(0.5, results.get(1).probability());
        assertEquals(1.0, results.get(2).probability());
        assertEquals(0.25, results.get(0).burnedRatio());
        assertEquals(0.75, results.get(0).intactRatio());
        assertEquals(1.0, results.get(2).burnedRatio());
        assertEquals(0.0, results.get(2).intactRatio());
    }
}
