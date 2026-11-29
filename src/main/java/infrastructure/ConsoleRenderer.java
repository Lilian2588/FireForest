package infrastructure;

import domain.CellState;
import domain.Forest;
import domain.Position;
import domain.ports.SimulationObserver;

import java.io.PrintStream;

public class ConsoleRenderer implements SimulationObserver {
    private final PrintStream out;

    public ConsoleRenderer() {
        this(System.out);
    }

    public ConsoleRenderer(PrintStream out) {
        this.out = out;
    }

    @Override
    public void onStep(int stepNumber, Forest forest) {
        out.println("Etape " + stepNumber);
        for (int row = 0; row < forest.getHeight(); row++) {
            for (int col = 0; col < forest.getWidth(); col++) {
                CellState state = forest.getState(new Position(row, col));
                char symbol = switch (state) {
                    case TREE -> '.';
                    case BURNING -> 'F';
                    case ASH -> '#';
                };
                out.print(symbol);
            }
            out.println();
        }
        out.println();
    }

    @Override
    public void onFinished(int totalSteps, Forest forest) {
        out.println(SimulationSummary.format(totalSteps, forest));
    }
}
