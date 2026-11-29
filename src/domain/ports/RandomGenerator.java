package domain.ports;

public interface RandomGenerator {
    boolean shouldPropagate(double probability);
}
