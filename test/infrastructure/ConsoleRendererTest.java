package infrastructure;

import domain.Forest;
import domain.Position;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConsoleRendererTest {
    @Test
    void rendersStatesAndFinalStatistics() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleRenderer renderer = new ConsoleRenderer(
                new PrintStream(output, true, StandardCharsets.UTF_8));
        Forest forest = new Forest(2, 2);
        forest.ignite(new Position(0, 0));
        renderer.onStep(0, forest);
        forest.extinguish(new Position(0, 0));
        renderer.onFinished(1, forest);

        String rendered = output.toString(StandardCharsets.UTF_8);
        assertTrue(rendered.contains("Etape 0"));
        assertTrue(rendered.contains("F"));
        assertTrue(rendered.contains("Bilan : 1 etapes"));
        assertTrue(rendered.contains("25.00%"));
    }
}
