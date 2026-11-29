package domain;

import domain.ports.RandomGenerator;
import domain.ports.SimulationObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SimulationEngineTest {

    @Test
    void initializesTheConfiguredInitialFires() {
        Forest forest = new Forest(3, 3);
        SimulationConfig config = new SimulationConfig(
                3, 3, 0.5, List.of(new Position(1, 1)), null);
        RandomGenerator random = probability -> false;

        new SimulationEngine(forest, config, random);

        assertEquals(CellState.BURNING, forest.getState(new Position(1, 1)));
        assertTrue(forest.getBurningCells().contains(new Position(1, 1)));
    }

    @Test
    void appliesPropagationSynchronously() {
        Forest forest = new Forest(3, 3);
        SimulationConfig config = new SimulationConfig(
                3, 3, 1.0, List.of(new Position(1, 1)), null);
        RandomGenerator random = probability -> true;
        SimulationEngine engine = new SimulationEngine(forest, config, random);

        engine.step();

        assertEquals(CellState.ASH, forest.getState(new Position(1, 1)));
        assertEquals(CellState.BURNING, forest.getState(new Position(0, 1)));
        assertEquals(CellState.BURNING, forest.getState(new Position(2, 1)));
        assertEquals(CellState.BURNING, forest.getState(new Position(1, 0)));
        assertEquals(CellState.BURNING, forest.getState(new Position(1, 2)));
        assertEquals(1, engine.getCurrentStep());
    }

    @Test
    void extinguishesTheInitialFireWithoutPropagation() {
        Forest forest = new Forest(1, 1);
        SimulationConfig config = new SimulationConfig(
                1, 1, 0.0, List.of(new Position(0, 0)), null);
        RandomGenerator random = probability -> false;
        SimulationEngine engine = new SimulationEngine(forest, config, random);

        engine.step();

        assertEquals(CellState.ASH, forest.getState(new Position(0, 0)));
        assertTrue(forest.getBurningCells().isEmpty());
        assertTrue(engine.isFinished());
    }

    @Test
    void propagatesFromACornerWithoutCrossingGridBounds() {
        Forest forest = new Forest(3, 3);
        SimulationConfig config = new SimulationConfig(
                3, 3, 1.0, List.of(new Position(0, 0)), null);
        RandomGenerator random = probability -> true;
        SimulationEngine engine = new SimulationEngine(forest, config, random);

        engine.step();

        assertEquals(CellState.ASH, forest.getState(new Position(0, 0)));
        assertEquals(CellState.BURNING, forest.getState(new Position(0, 1)));
        assertEquals(CellState.BURNING, forest.getState(new Position(1, 0)));
        assertEquals(2, forest.getBurningCells().size());
        assertFalse(forest.getBurningCells().contains(new Position(-1, 0)));
        assertFalse(forest.getBurningCells().contains(new Position(0, -1)));
    }

    @Test
    void runNotifiesObserverOfInitialStepsAndCompletion() {
        Forest forest = new Forest(3, 3);
        SimulationConfig config = new SimulationConfig(
                3, 3, 0.0, List.of(new Position(1, 1)), null);
        RandomGenerator random = probability -> false;
        RecordingObserver observer = new RecordingObserver();

        new SimulationEngine(forest, config, random, List.of(observer)).run();

        assertEquals(List.of(0, 1), observer.steps);
        assertEquals(1, observer.finishedAfter);
    }

    @Test
    void runStopsWhenNoPropagationOccurs() {
        Forest forest = new Forest(3, 3);
        SimulationConfig config = new SimulationConfig(
                3, 3, 0.0, List.of(new Position(1, 1)), null);
        RandomGenerator random = probability -> false;

        SimulationEngine engine = new SimulationEngine(forest, config, random);
        engine.run();

        assertFalse(forest.getBurningCells().contains(new Position(1, 1)));
        assertEquals(1, engine.getCurrentStep());
        assertTrue(engine.isFinished());
    }

    private static final class RecordingObserver implements SimulationObserver {
        private final List<Integer> steps = new java.util.ArrayList<>();
        private int finishedAfter = -1;

        @Override
        public void onStep(int stepNumber, Forest forest) {
            steps.add(stepNumber);
        }

        @Override
        public void onFinished(int totalSteps, Forest forest) {
            finishedAfter = totalSteps;
        }
    }
}
