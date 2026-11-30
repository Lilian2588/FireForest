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

    public void save(SimulationConfig config) throws IOException {
        save(config, DEFAULT_PATH);
    }

    public void save(SimulationConfig config, String filePath) throws IOException {
        save(config, Path.of(filePath));
    }

    public void save(SimulationConfig config, Path filePath) throws IOException {
        ConfigDto dto = new ConfigDto();
        dto.height = config.height();
        dto.width = config.width();
        dto.propagationProbability = config.propagationProbability();
        dto.initialFires = config.initialFires().stream()
                .map(PositionDto::new)
                .toList();
        dto.seed = config.seed();
        Files.writeString(filePath, gson.toJson(dto), StandardCharsets.UTF_8);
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

        private PositionDto() {
        }

        private PositionDto(Position position) {
            row = position.row();
            col = position.col();
        }
    }
}
