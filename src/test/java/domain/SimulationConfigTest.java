package domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SimulationConfigTest {
    @Test
    void rejectsNonFinitePropagationProbabilities() {
        List<Position> initialFires = List.of(new Position(0, 0));

        assertThrows(IllegalArgumentException.class,
                () -> new SimulationConfig(1, 1, Double.NaN, initialFires, null));
        assertThrows(IllegalArgumentException.class,
                () -> new SimulationConfig(1, 1, Double.POSITIVE_INFINITY, initialFires, null));
        assertThrows(IllegalArgumentException.class,
                () -> new SimulationConfig(1, 1, Double.NEGATIVE_INFINITY, initialFires, null));
    }

    @Test
    void copiesInitialFiresToPreserveConfigurationImmutability() {
        List<Position> initialFires = new ArrayList<>(List.of(new Position(0, 0)));
        SimulationConfig config = new SimulationConfig(1, 1, 0.5, initialFires, null);

        initialFires.add(new Position(0, 0));

        assertEquals(List.of(new Position(0, 0)), config.initialFires());
        assertThrows(UnsupportedOperationException.class,
                () -> config.initialFires().add(new Position(0, 0)));
    }
}
