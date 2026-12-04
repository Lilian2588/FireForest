package infrastructure;

import domain.SimulationConfig;
import infrastructure.MonteCarloExperiment.Result;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Collections;
import java.util.List;

public class ExperimentFrame extends JFrame {
    private final SimulationConfig baseConfig;
    private final JTextField experimentCountField = new JTextField("1000");
    private final JTextField probabilityPointsField = new JTextField("11");
    private final JLabel statusLabel = new JLabel("Pret");
    private final ExperimentChart chart = new ExperimentChart();

    public ExperimentFrame(SimulationConfig baseConfig) {
        super("Experiences Monte-Carlo");
        this.baseConfig = baseConfig;
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        add(createControlPanel(), BorderLayout.NORTH);
        add(chart, BorderLayout.CENTER);
        chart.setPreferredSize(new Dimension(700, 450));
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        fields.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        experimentCountField.setPreferredSize(new Dimension(
                70, experimentCountField.getPreferredSize().height));
        probabilityPointsField.setPreferredSize(new Dimension(
                70, probabilityPointsField.getPreferredSize().height));
        fields.add(new JLabel("Nombre d'experiences"));
        fields.add(experimentCountField);
        fields.add(new JLabel("Points de probabilite"));
        fields.add(probabilityPointsField);
        JButton runButton = new JButton("Lancer");
        runButton.addActionListener(event -> runExperiments());
        fields.add(runButton);
        fields.add(statusLabel);
        panel.add(fields, BorderLayout.CENTER);
        return panel;
    }

    private void runExperiments() {
        try {
            int experimentCount = MonteCarloExperiment.validateExperimentCount(
                    experimentCountField.getText());
            int probabilityPoints = MonteCarloExperiment.validateProbabilityPoints(
                    probabilityPointsField.getText());
            statusLabel.setText("Calcul en cours...");

            SwingWorker<List<Result>, Void> worker =
                    new SwingWorker<>() {
                        @Override
                        protected List<Result> doInBackground() {
                            return MonteCarloExperiment.run(
                                    baseConfig,
                                    experimentCount,
                                    probabilityPoints);
                        }

                        @Override
                        protected void done() {
                            try {
                                chart.setResults(get());
                                statusLabel.setText(
                                        experimentCount + " experiences "
                                                + probabilityPoints
                                                + " probabilites");
                            } catch (Exception exception) {
                                statusLabel.setText(
                                        "Erreur : " + exception.getMessage());
                            }
                        }
                    };
            worker.execute();
        } catch (Exception exception) {
            statusLabel.setText("Erreur : " + exception.getMessage());
        }
    }

    private static final class ExperimentChart extends JPanel {
        private List<Result> results = Collections.emptyList();

        private void setResults(List<Result> results) {
            this.results = results;
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int left = 60;
            int right = getWidth() - 30;
            int top = 30;
            int bottom = getHeight() - 50;

            g.setColor(Color.LIGHT_GRAY);
            for (int index = 0; index <= 10; index++) {
                int y = bottom - index * (bottom - top) / 10;
                g.drawLine(left, y, right, y);
                g.drawString(Integer.toString(index * 10), 20, y + 4);
            }
            g.setColor(Color.BLACK);
            g.drawLine(left, bottom, right, bottom);
            g.drawLine(left, top, left, bottom);
            g.drawString("Probabilite", (left + right) / 2 - 30, getHeight() - 10);

            if (results.isEmpty()) {
                g.drawString("Lancez les experiences pour afficher le graphique.",
                        left + 20, top + 20);
                return;
            }

            drawLine(g, left, right, top, bottom, true);
            drawLine(g, left, right, top, bottom, false);

            g.setColor(new Color(220, 40, 40));
            g.fillRect(right - 230, 12, 12, 12);
            g.setColor(Color.BLACK);
            g.drawString("Cases brulees", right - 210, 22);
            g.setColor(new Color(34, 139, 34));
            g.fillRect(right - 95, 12, 12, 12);
            g.setColor(Color.BLACK);
            g.drawString("Intact", right - 75, 22);

            for (int index = 0; index < results.size(); index++) {
                Result result = results.get(index);
                int x = left + (int) (result.probability()
                        * (right - left));
                g.drawString(String.format("%.2f", result.probability()),
                        x - 12, bottom + 20);
            }
        }

        private void drawLine(
                Graphics2D g,
                int left,
                int right,
                int top,
                int bottom,
                boolean burned) {
            g.setColor(burned
                    ? new Color(220, 40, 40)
                    : new Color(34, 139, 34));
            int previousX = -1;
            int previousY = -1;
            for (Result result : results) {
                int x = left + (int) (result.probability()
                        * (right - left));
                double ratio = burned
                        ? result.burnedRatio()
                        : result.intactRatio();
                int y = bottom - (int) (ratio * (bottom - top));
                if (previousX >= 0) {
                    g.drawLine(previousX, previousY, x, y);
                }
                g.fillOval(x - 4, y - 4, 8, 8);
                previousX = x;
                previousY = y;
            }
        }
    }
}
