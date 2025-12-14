package academy.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigLoaderTest {
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
    private final ConfigParser parser = new ConfigParser();
    private final ConfigValidator validator = new ConfigValidator();

    @Test
    void cliShouldOverrideFile(@TempDir Path tempDir) throws IOException {
        Path configPath = tempDir.resolve("config.json");
        String json =
                """
                {
                  "size": {"width": 640, "height": 480},
                  "iteration_count": 1000,
                  "output_path": "file.png",
                  "threads": 2,
                  "seed": 42,
                  "functions": [{"name": "swirl", "weight": 1.0}],
                  "affine_params": [{"a":1,"b":0,"c":0,"d":0,"e":1,"f":0}]
                }
                """;
        Files.writeString(configPath, json);

        ConfigLoader loader = new ConfigLoader(mapper, parser, validator);
        CliOptions cli = new CliOptions(800, 600, null, "override.png", 4, 99.0, null, null, true, 2.2, 3);

        FlameConfig config = loader.load(configPath.toFile(), cli);

        assertThat(config.size().width()).isEqualTo(800);
        assertThat(config.size().height()).isEqualTo(600);
        assertThat(config.outputPath()).isEqualTo("override.png");
        assertThat(config.threads()).isEqualTo(4);
        assertThat(config.seed()).isEqualTo(99.0);
        assertThat(config.gammaCorrection()).isTrue();
        assertThat(config.symmetryLevel()).isEqualTo(3);
        // Values from file should remain when CLI doesn't override
        assertThat(config.iterationCount()).isEqualTo(1000);
    }
}
