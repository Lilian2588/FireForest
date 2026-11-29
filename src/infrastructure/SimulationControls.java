package infrastructure;

public final class SimulationControls {
    public enum State {
        READY,
        RUNNING,
        PAUSED,
        FINISHED
    }

    private State state = State.READY;

    public State getState() {
        return state;
    }

    public void start() {
        state = State.RUNNING;
    }

    public void pause() {
        if (state == State.RUNNING) {
            state = State.PAUSED;
        }
    }

    public void reset() {
        state = State.READY;
    }

    public void finish() {
        state = State.FINISHED;
    }
}
