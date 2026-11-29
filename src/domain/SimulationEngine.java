package domain;

import domain.ports.RandomGenerator;
import domain.ports.SimulationObserver;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class SimulationEngine {
    private final Forest forest;
    private final SimulationConfig config;
    private final RandomGenerator random;
    private final List<SimulationObserver> observers = new ArrayList<>();
    private int currentStep = 0;

    public SimulationEngine(Forest forest, SimulationConfig config, RandomGenerator random, List<SimulationObserver> observers) {
        this.forest = Objects.requireNonNull(forest, "forest");
        this.config = Objects.requireNonNull(config, "config");
        this.random = Objects.requireNonNull(random, "random");
        if (observers != null) {
            this.observers.addAll(observers);
        }
        initialize();
    }

    public SimulationEngine(Forest forest, SimulationConfig config, RandomGenerator random) {
        this(forest, config, random, Collections.emptyList());
    }

    public SimulationEngine(SimulationConfig config, RandomGenerator random, List<SimulationObserver> observers) {
        this(new Forest(config.height(), config.width()), config, random, observers);
    }

    public SimulationEngine(SimulationConfig config, RandomGenerator random) {
        this(config, random, Collections.emptyList());
    }

    private void initialize() {
        for (Position pos : config.initialFires()) {
            forest.ignite(pos);
        }
    }

    public void step() {
        Set<Position> currentBurning = forest.getBurningCells();
        if (currentBurning.isEmpty()) return;

        Set<Position> nextBurning = new HashSet<>();
        
        for (Position burning : currentBurning) {
            List<Position> neighbors = burning.neighbors(forest.getHeight(), forest.getWidth());
            for (Position neighbor : neighbors) {
                if (forest.getState(neighbor) == CellState.TREE) {
                    if (random.shouldPropagate(config.propagationProbability())) {
                        nextBurning.add(neighbor);
                    }
                }
            }
        }

        // Apply changes
        for (Position burning : currentBurning) {
            forest.extinguish(burning);
        }
        for (Position next : nextBurning) {
            forest.ignite(next);
        }

        currentStep++;
        notifyStep();
    }

    public void run() {
        notifyStep(); // Initial state
        while (!isFinished()) {
            step();
        }
        notifyFinished();
    }

    public void run(SimulationObserver observer) {
        if (observer != null) {
            observers.add(observer);
        }
        run();
    }

    public boolean isFinished() {
        return forest.getBurningCells().isEmpty();
    }

    private void notifyStep() {
        for (SimulationObserver observer : observers) {
            observer.onStep(currentStep, forest);
        }
    }

    private void notifyFinished() {
        for (SimulationObserver observer : observers) {
            observer.onFinished(currentStep, forest);
        }
    }

    public int getCurrentStep() {
        return currentStep;
    }

    public Forest getForest() {
        return forest;
    }
}
