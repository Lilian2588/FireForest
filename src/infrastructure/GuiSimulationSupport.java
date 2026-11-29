package infrastructure;

import domain.CellState;
import domain.Forest;
import domain.Position;
import domain.SimulationConfig;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class GuiSimulationSupport {
    private GuiSimulationSupport() {
    }

    public static int validateTimeStep(String text) {
        try {
            int timeStep = Integer.parseInt(text.trim());
            if (timeStep < 10 || timeStep > 10_000) {
                throw new IllegalArgumentException(
                        "Le timestep doit etre compris entre 10 et 10000 ms.");
            }
            return timeStep;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Le timestep doit etre un entier.");
        }
    }

    public static SimulationConfig createConfig(
            String heightText,
            String widthText,
            String probabilityText,
            String initialFiresText,
            String seedText) {
        int height = parsePositiveInteger(heightText, "hauteur");
        int width = parsePositiveInteger(widthText, "largeur");

        double probability;
        try {
            probability = Double.parseDouble(probabilityText.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("La probabilite doit etre un nombre.");
        }

        List<Position> initialFires = parseInitialFires(initialFiresText);
        for (Position position : initialFires) {
            if (position.row() < 0 || position.row() >= height
                    || position.col() < 0 || position.col() >= width) {
                throw new IllegalArgumentException(
                        "Le foyer (" + position.row() + ", " + position.col()
                                + ") est hors de la grille.");
            }
        }

        Long seed = null;
        if (!seedText.trim().isEmpty()) {
            try {
                seed = Long.parseLong(seedText.trim());
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("La seed doit etre un entier ou vide.");
            }
        }
        return new SimulationConfig(height, width, probability, initialFires, seed);
    }

    public static List<Position> parseInitialFires(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Veuillez saisir au moins un foyer initial.");
        }
        List<Position> result = new ArrayList<>();
        for (String item : text.split("[;]")) {
            String[] coordinates = item.trim().split(",");
            if (coordinates.length != 2) {
                throw new IllegalArgumentException(
                        "Format des foyers invalide. Utilisez ligne,colonne, par exemple 2,3.");
            }
            try {
                result.add(new Position(
                        Integer.parseInt(coordinates[0]),
                        Integer.parseInt(coordinates[1])));
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException(
                        "Les foyers doivent contenir des coordonnees entieres.");
            }
        }
        return result;
    }

    private static int parsePositiveInteger(String text, String fieldName) {
        try {
            int value = Integer.parseInt(text.trim());
            if (value <= 0) {
                throw new IllegalArgumentException(
                        "La " + fieldName + " doit etre strictement positive.");
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "La " + fieldName + " doit etre un entier.");
        }
    }

    public static Color colorFor(CellState state) {
        return switch (state) {
            case TREE -> new Color(34, 139, 34);
            case BURNING -> new Color(220, 40, 40);
            case ASH -> new Color(110, 110, 110);
        };
    }

    public static int countBurnedCells(Forest forest) {
        int count = 0;
        for (int row = 0; row < forest.getHeight(); row++) {
            for (int col = 0; col < forest.getWidth(); col++) {
                if (forest.getState(new Position(row, col)) == CellState.ASH) {
                    count++;
                }
            }
        }
        return count;
    }

    public static String formatSummary(int steps, Forest forest) {
        int burntCells = countBurnedCells(forest);
        int totalCells = forest.getHeight() * forest.getWidth();
        double percentage = totalCells == 0 ? 0 : burntCells * 100.0 / totalCells;
        return String.format(java.util.Locale.ROOT,
                "Bilan : %d etapes, %d cases brulees (%.2f%%)",
                steps, burntCells, percentage);
    }
}
