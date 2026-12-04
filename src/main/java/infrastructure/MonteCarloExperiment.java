package infrastructure;

import domain.CellState;
import domain.Position;
import domain.SimulationConfig;
import domain.SimulationEngine;

import java.util.ArrayList;
import java.util.List;

public final class MonteCarloExperiment {
    private MonteCarloExperiment() {
    }

    public record Result(
            double probability,
            double burnedRatio,
            double intactRatio) {
    }

    public static int validateExperimentCount(String text) {
        try {
            int count = Integer.parseInt(text.trim());
            if (count < 1 || count > 10_000) {
                throw new IllegalArgumentException(
                        "Le nombre d'experiences doit etre compris entre 1 et 10000.");
            }
            return count;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Le nombre d'experiences doit etre un entier.");
        }
    }

    public static int validateProbabilityPoints(String text) {
        try {
            int points = Integer.parseInt(text.trim());
            if (points < 2 || points > 101) {
                throw new IllegalArgumentException(
                        "Le nombre de probabilites doit etre compris entre 2 et 101.");
            }
            return points;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Le nombre de probabilites doit etre un entier.");
        }
    }

    public static List<Result> run(
            SimulationConfig baseConfig,
            int experimentCount,
            int probabilityPoints) {
        if (experimentCount < 1 || probabilityPoints < 2) {
            throw new IllegalArgumentException(
                    "Parametres d'experience invalides.");
        }

        List<Result> results = new ArrayList<>();
        for (int pointIndex = 0; pointIndex < probabilityPoints; pointIndex++) {
            double probability = probabilityPoints == 1
                    ? 0.0
                    : (double) pointIndex / (probabilityPoints - 1);
            double burnedTotal = 0.0;
            double intactTotal = 0.0;

            for (int experimentIndex = 0;
                 experimentIndex < experimentCount;
                 experimentIndex++) {
                Long seed = deriveSeed(baseConfig.seed(),
                        pointIndex, experimentIndex);
                SimulationConfig config = new SimulationConfig(
                        baseConfig.height(),
                        baseConfig.width(),
                        probability,
                        baseConfig.initialFires(),
                        seed);
                SimulationEngine engine = new SimulationEngine(
                        config, new DefaultRandomGenerator(seed));
                engine.run();

                int burned = 0;
                int intact = 0;
                int total = baseConfig.height() * baseConfig.width();
                for (int row = 0; row < baseConfig.height(); row++) {
                    for (int col = 0; col < baseConfig.width(); col++) {
                        CellState state = engine.getForest().getState(
                                new Position(row, col));
                        if (state == CellState.ASH) {
                            burned++;
                        } else if (state == CellState.TREE) {
                            intact++;
                        }
                    }
                }
                burnedTotal += (double) burned / total;
                intactTotal += (double) intact / total;
            }

            results.add(new Result(
                    probability,
                    burnedTotal / experimentCount,
                    intactTotal / experimentCount));
        }
        return results;
    }

    private static Long deriveSeed(Long baseSeed, int pointIndex, int experimentIndex) {
        if (baseSeed == null) {
            return null;
        }
        long offset = ((long) pointIndex * 10_000L) + experimentIndex;
        return baseSeed + offset;
    }
}
