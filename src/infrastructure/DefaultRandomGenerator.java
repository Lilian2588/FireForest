package infrastructure;

import domain.ports.RandomGenerator;

import java.util.Random;

public class DefaultRandomGenerator implements RandomGenerator {
    private final Random random;

    public DefaultRandomGenerator() {
        this.random = new Random();
    }

    public DefaultRandomGenerator(Long seed) {
        this.random = seed == null ? new Random() : new Random(seed);
    }

    @Override
    public boolean shouldPropagate(double probability) {
        if (probability <= 0) {
            return false;
        }
        if (probability >= 1) {
            return true;
        }
        return random.nextDouble() < probability;
    }
}
