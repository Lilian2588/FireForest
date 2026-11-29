package infrastructure;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DefaultRandomGeneratorTest {
    @Test
    void handlesProbabilityBoundariesDeterministically() {
        DefaultRandomGenerator random = new DefaultRandomGenerator(123L);

        assertFalse(random.shouldPropagate(0));
        assertTrue(random.shouldPropagate(1));
    }

    @Test
    void returnsAConsistentSequenceForTheSameSeed() {
        DefaultRandomGenerator first = new DefaultRandomGenerator(123L);
        DefaultRandomGenerator second = new DefaultRandomGenerator(123L);

        for (int index = 0; index < 20; index++) {
            assertEqualsResult(first.shouldPropagate(0.5), second.shouldPropagate(0.5));
        }
    }

    private void assertEqualsResult(boolean first, boolean second) {
        org.junit.jupiter.api.Assertions.assertEquals(first, second);
    }
}
