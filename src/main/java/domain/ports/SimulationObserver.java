package domain.ports;

import domain.Forest;

public interface SimulationObserver {
    void onStep(int stepNumber, Forest forest);
    void onFinished(int totalSteps, Forest forest);
}
