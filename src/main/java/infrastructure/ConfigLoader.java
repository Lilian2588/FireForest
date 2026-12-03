package infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import domain.Position;
import domain.SimulationConfig;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ConfigLoader {
    private static final String CONFIG_BASE_NAME = "parametersConfig";
    private static final String CONFIG_EXTENSION = ".json";
    private static final Path DEFAULT_PATH =
            Path.of(CONFIG_BASE_NAME + CONFIG_EXTENSION);
    private static final Path LOCAL_PATH =
            Path.of(CONFIG_BASE_NAME + ".local" + CONFIG_EXTENSION);
    private final Gson gson = new Gson();
    private final Path defaultPath;
    private final Path localPath;

    public ConfigLoader() {
        this(DEFAULT_PATH, LOCAL_PATH);
    }

    ConfigLoader(Path defaultPath, Path localPath) {
        this.defaultPath = defaultPath;
        this.localPath = localPath;
    }

    public SimulationConfig load() throws IOException {
        JsonObject defaults = parseJsonObject(
                Files.readString(defaultPath, StandardCharsets.UTF_8));
        if (Files.exists(localPath)) {
            JsonObject local = parseJsonObject(
                    Files.readString(localPath, StandardCharsets.UTF_8));
            merge(defaults, local);
        }
        return parseConfig(gson.toJson(defaults));
    }

    public SimulationConfig load(String filePath) throws IOException {
        return load(Path.of(filePath));
    }

    public SimulationConfig load(Path filePath) throws IOException {
        String json = Files.readString(filePath, StandardCharsets.UTF_8);
        return parseConfig(json);
    }

    private JsonObject parseJsonObject(String json) {
        try {
            JsonElement element = JsonParser.parseString(json);
            if (!element.isJsonObject()) {
                throw new IllegalArgumentException(
                        "Invalid JSON configuration: expected an object");
            }
            return element.getAsJsonObject();
        } catch (JsonParseException exception) {
            throw new IllegalArgumentException("Invalid JSON configuration", exception);
        }
    }

    private SimulationConfig parseConfig(String json) {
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

    private void merge(JsonObject defaults, JsonObject overrides) {
        for (String key : overrides.keySet()) {
            JsonElement override = overrides.get(key);
            JsonElement defaultValue = defaults.get(key);
            if (override.isJsonObject() && defaultValue != null
                    && defaultValue.isJsonObject()) {
                merge(defaultValue.getAsJsonObject(), override.getAsJsonObject());
            } else {
                defaults.add(key, override.deepCopy());
            }
        }
    }

    public void save(SimulationConfig config) throws IOException {
        save(config, localPath);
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
