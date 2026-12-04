package infrastructure;

import domain.Position;
import domain.SimulationConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ConfigLoaderTest {
    @TempDir
    Path tempDir;

    @Test
    void loadsAndMapsAJsonConfiguration() throws Exception {
        Path configFile = tempDir.resolve("config.json");
        Files.writeString(configFile, """
                {
                  "height": 4,
                  "width": 5,
                  "propagationProbability": 0.25,
                  "initialFires": [
                    { "row": 1, "col": 2 }
                  ],
                  "seed": 42
                }
                """, StandardCharsets.UTF_8);

        SimulationConfig config = new ConfigLoader().load(configFile);

        assertEquals(4, config.height());
        assertEquals(5, config.width());
        assertEquals(0.25, config.propagationProbability());
        assertEquals(List.of(new Position(1, 2)), config.initialFires());
        assertEquals(42L, config.seed());
    }

    @Test
    void rejectsInvalidProbabilityThroughSimulationConfigValidation() throws Exception {
        Path configFile = tempDir.resolve("config.json");
        Files.writeString(configFile, """
                {
                  "height": 2,
                  "width": 2,
                  "propagationProbability": 1.5,
                  "initialFires": [
                    { "row": 0, "col": 0 }
                  ],
                  "seed": null
                }
                """, StandardCharsets.UTF_8);

        assertThrows(IllegalArgumentException.class,
                () -> new ConfigLoader().load(configFile));
    }

    @Test
    void savesConfigurationWithoutTimeStep() throws Exception {
        Path configFile = tempDir.resolve("saved.json");
        SimulationConfig config = new SimulationConfig(
                3,
                4,
                0.75,
                List.of(new Position(1, 2)),
                123L);

        new ConfigLoader().save(config, configFile);

        SimulationConfig loaded = new ConfigLoader().load(configFile);
        assertEquals(config, loaded);
        String json = Files.readString(configFile, StandardCharsets.UTF_8);
        assertFalse(json.contains("timeStep"));
        assertFalse(json.contains("timestep"));
    }

    @Test
    void loadsLocalOverridesOnTopOfDefaultsAndSavesToLocalFile() throws Exception {
        Path defaultsFile = tempDir.resolve("parametersConfig.json");
        Path localFile = tempDir.resolve("parametersConfig.local.json");
        String defaults = """
                {
                  "height": 4,
                  "width": 5,
                  "propagationProbability": 0.25,
                  "initialFires": [{ "row": 1, "col": 2 }],
                  "seed": 42
                }
                """;
        Files.writeString(defaultsFile, defaults, StandardCharsets.UTF_8);
        Files.writeString(localFile, """
                {
                  "height": 2,
                  "propagationProbability": 0.5
                }
                """, StandardCharsets.UTF_8);

        ConfigLoader loader = new ConfigLoader(defaultsFile, localFile);
        SimulationConfig config = loader.load();

        assertEquals(2, config.height());
        assertEquals(5, config.width());
        assertEquals(0.5, config.propagationProbability());
        assertEquals(List.of(new Position(1, 2)), config.initialFires());
        assertEquals(42L, config.seed());

        loader.save(config);

        assertEquals(defaults, Files.readString(defaultsFile, StandardCharsets.UTF_8));
        assertEquals(config, loader.load());
    }
}
