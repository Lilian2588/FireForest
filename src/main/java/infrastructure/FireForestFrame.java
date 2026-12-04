package infrastructure;

import domain.Forest;
import domain.Position;
import domain.SimulationConfig;
import domain.SimulationEngine;
import domain.ports.RandomGenerator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

public class FireForestFrame extends JFrame {
    private final ConfigLoader configLoader = new ConfigLoader();
    private final JTextField heightField = new JTextField();
    private final JTextField widthField = new JTextField();
    private final JTextField probabilityField = new JTextField();
    private final JTextField initialFiresField = new JTextField();
    private final JTextField seedField = new JTextField();
    private final JTextField timeStepField = new JTextField("500");
    private final JLabel statusLabel = new JLabel("Configuration");
    private final JPanel gridPanel = new JPanel();
    private SimulationEngine engine;
    private Timer timer;
    private final SimulationControls controls = new SimulationControls();

    public FireForestFrame() {
        super("FireForest");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        loadConfigurationFields();
        add(createConfigurationPanel(), BorderLayout.NORTH);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(gridPanel), BorderLayout.CENTER);
        add(createControlPanel(), BorderLayout.SOUTH);
    }

    private void loadConfigurationFields() {
        try {
            SimulationConfig config = configLoader.load();
            heightField.setText(Integer.toString(config.height()));
            widthField.setText(Integer.toString(config.width()));
            probabilityField.setText(Double.toString(config.propagationProbability()));
            initialFiresField.setText(formatInitialFires(config.initialFires()));
            seedField.setText(config.seed() == null ? "" : Long.toString(config.seed()));
        } catch (Exception exception) {
            heightField.setText("10");
            widthField.setText("10");
            probabilityField.setText("0.5");
            initialFiresField.setText("0,0");
            seedField.setText("");
            statusLabel.setText("Configuration invalide : " + exception.getMessage());
        }
    }

    private JPanel createConfigurationPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 4, 8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Configuration"));
        panel.add(new JLabel("Hauteur"));
        panel.add(heightField);
        panel.add(new JLabel("Largeur"));
        panel.add(widthField);
        panel.add(new JLabel("Probabilite"));
        panel.add(probabilityField);
        panel.add(new JLabel("Foyers (ligne,colonne)"));
        panel.add(initialFiresField);
        panel.add(new JLabel("Seed"));
        panel.add(seedField);
        panel.add(new JLabel("Timestep (ms)"));
        panel.add(timeStepField);
        return panel;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel();
        JButton startButton = new JButton("Demarrer");
        JButton pauseButton = new JButton("Pause");
        JButton resetButton = new JButton("Reinitialiser");
        JButton experimentButton = new JButton("Experiences");
        startButton.addActionListener(event -> startOrResume());
        pauseButton.addActionListener(event -> pause());
        resetButton.addActionListener(event -> reset());
        experimentButton.addActionListener(event -> openExperimentWindow());
        buttons.add(startButton);
        buttons.add(pauseButton);
        buttons.add(resetButton);
        buttons.add(experimentButton);
        panel.add(buttons, BorderLayout.WEST);
        panel.add(statusLabel, BorderLayout.CENTER);
        return panel;
    }

    private void openExperimentWindow() {
        try {
            SimulationConfig config = GuiSimulationSupport.createConfig(
                    heightField.getText(),
                    widthField.getText(),
                    probabilityField.getText(),
                    initialFiresField.getText(),
                    seedField.getText());
            new ExperimentFrame(config).setVisible(true);
        } catch (Exception exception) {
            statusLabel.setText("Erreur : " + exception.getMessage());
        }
    }

    private void startOrResume() {
        if (timer != null && timer.isRunning()) {
            return;
        }
        if (engine == null || controls.getState() == SimulationControls.State.FINISHED) {
            startNewSimulation();
            return;
        }
        configureTimer(GuiSimulationSupport.validateTimeStep(timeStepField.getText()));
        timer.start();
        controls.start();
        statusLabel.setText("Simulation en cours");
    }

    private void startNewSimulation() {
        try {
            SimulationConfig config = GuiSimulationSupport.createConfig(
                    heightField.getText(),
                    widthField.getText(),
                    probabilityField.getText(),
                    initialFiresField.getText(),
                    seedField.getText());
            int timeStep = GuiSimulationSupport.validateTimeStep(timeStepField.getText());
            configLoader.save(config);
            RandomGenerator random = new DefaultRandomGenerator(config.seed());
            engine = new SimulationEngine(config, random);
            render(engine.getForest());
            configureTimer(timeStep);
            timer.start();
            controls.start();
            statusLabel.setText("Etape 0");
        } catch (Exception exception) {
            statusLabel.setText("Erreur : " + exception.getMessage());
        }
    }

    private void configureTimer(int timeStep) {
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(timeStep, event -> {
            if (engine == null || engine.isFinished()) {
                timer.stop();
                return;
            }
            engine.step();
            render(engine.getForest());
            statusLabel.setText("Etape " + engine.getCurrentStep());
            if (engine.isFinished()) {
                timer.stop();
                controls.finish();
                statusLabel.setText(SimulationSummary.format(
                        engine.getCurrentStep(), engine.getForest()));
            }
        });
        timer.setRepeats(true);
    }

    private void pause() {
        if (timer != null) {
            timer.stop();
        }
        controls.pause();
        statusLabel.setText("Pause - etape "
                + (engine == null ? 0 : engine.getCurrentStep()));
    }

    private void reset() {
        if (timer != null) {
            timer.stop();
        }
        engine = null;
        controls.reset();
        gridPanel.removeAll();
        gridPanel.revalidate();
        gridPanel.repaint();
        statusLabel.setText("Configuration reinitialisee");
    }

    private void render(Forest forest) {
        gridPanel.removeAll();
        gridPanel.setLayout(new GridLayout(
                forest.getHeight(), forest.getWidth()));
        for (int row = 0; row < forest.getHeight(); row++) {
            for (int col = 0; col < forest.getWidth(); col++) {
                JLabel cell = new JLabel("", SwingConstants.CENTER);
                cell.setOpaque(true);
                cell.setPreferredSize(new Dimension(26, 26));
                cell.setBorder(BorderFactory.createLineBorder(java.awt.Color.WHITE));
                cell.setBackground(GuiSimulationSupport.colorFor(
                        forest.getState(new Position(row, col))));
                gridPanel.add(cell);
            }
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private String formatInitialFires(List<Position> initialFires) {
        StringBuilder text = new StringBuilder();
        for (int index = 0; index < initialFires.size(); index++) {
            if (index > 0) {
                text.append(';');
            }
            Position position = initialFires.get(index);
            text.append(position.row()).append(',').append(position.col());
        }
        return text.toString();
    }
}
