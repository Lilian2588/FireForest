import domain.SimulationConfig;
import domain.SimulationEngine;
import infrastructure.ConfigLoader;
import infrastructure.ConsoleRenderer;
import infrastructure.DefaultRandomGenerator;
import infrastructure.FireForestFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--gui")) {
            SwingUtilities.invokeLater(() -> new FireForestFrame().setVisible(true));
            return;
        }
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
