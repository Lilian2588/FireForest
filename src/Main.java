import domain.SimulationConfig;
import domain.SimulationEngine;
import infrastructure.ConfigLoader;
import infrastructure.ConsoleRenderer;
import infrastructure.DefaultRandomGenerator;

public class Main {
    public static void main(String[] args) {
        try {
            ConfigLoader configLoader = new ConfigLoader();
            SimulationConfig config = args.length == 0
                    ? configLoader.load()
                    : configLoader.load(args[0]);

            DefaultRandomGenerator random = new DefaultRandomGenerator(config.seed());
            ConsoleRenderer renderer = new ConsoleRenderer();
            SimulationEngine engine = new SimulationEngine(
                    config,
                    random,
                    java.util.List.of(renderer));
            engine.run();
        } catch (Exception exception) {
            System.err.println("Impossible de lancer la simulation : " + exception.getMessage());
        }
    }
}
