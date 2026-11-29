package infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import domain.Position;
import domain.SimulationConfig;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ConfigLoader {
    private static final Path DEFAULT_PATH = Path.of("parametersConfig.json");
    private final Gson gson = new Gson();

    public SimulationConfig load() throws IOException {
        return load(DEFAULT_PATH);
    }

    public SimulationConfig load(String filePath) throws IOException {
        return load(Path.of(filePath));
    }

    public SimulationConfig load(Path filePath) throws IOException {
        String json = Files.readString(filePath, StandardCharsets.UTF_8);
        try {
            ConfigDto dto = gson.fromJson(json, ConfigDto.class);
            if (dto == null) {
                throw new IllegalArgumentException("Configuration file is empty");
            }
            List<Position> initialFires = dto.initialFires == null
                    ? List.of()
                    : dto.initialFires.stream()
                            .map(fire -> new Position(fire.row, fire.col))
                            .toList();
            return new SimulationConfig(
                    dto.height,
                    dto.width,
                    dto.propagationProbability,
                    initialFires,
                    dto.seed);
        } catch (JsonParseException exception) {
            throw new IllegalArgumentException("Invalid JSON configuration", exception);
        }
    }

    private static class ConfigDto {
        private int height;
        private int width;
        private double propagationProbability;
        private List<PositionDto> initialFires;
        private Long seed;
    }

    private static class PositionDto {
        private int row;
        private int col;
    }
}
