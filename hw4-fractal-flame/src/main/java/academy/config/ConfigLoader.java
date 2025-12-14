package academy.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConfigLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigLoader.class);

    private final ObjectMapper mapper;
    private final ConfigParser parser;
    private final ConfigValidator validator;

    public ConfigLoader(ObjectMapper mapper, ConfigParser parser, ConfigValidator validator) {
        this.mapper = mapper;
        this.parser = parser;
        this.validator = validator;
    }

    public FlameConfig load(File configPath, CliOptions cliOptions) {
        FlameConfig config = FlameConfig.defaults();
        if (configPath != null) {
            FlameConfig fromFile = readConfig(configPath);
            config = merge(config, fromFile);
            LOGGER.atInfo()
                    .addKeyValue("configFile", configPath.getAbsolutePath())
                    .log("Конфиг загружен");
        }
        config = applyCli(config, cliOptions);
        validator.validateOrThrow(config);
        return config;
    }

    private FlameConfig readConfig(File configPath) {
        try {
            return mapper.readValue(configPath, FlameConfig.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать конфиг " + configPath, e);
        }
    }

    private FlameConfig applyCli(FlameConfig base, CliOptions cli) {
        if (cli == null) {
            return base;
        }
        Size size = base.size();
        if (cli.width() != null || cli.height() != null) {
            int w = cli.width() != null ? cli.width() : base.size().width();
            int h = cli.height() != null ? cli.height() : base.size().height();
            size = new Size(w, h);
        }
        int iterations = cli.iterationCount() != null ? cli.iterationCount() : base.iterationCount();
        String output = cli.outputPath() != null ? parser.normalizeOutput(cli.outputPath()) : base.outputPath();
        int threads = cli.threads() != null ? cli.threads() : base.threads();
        double seed = cli.seed() != null ? cli.seed() : base.seed();
        boolean gammaCorrection = cli.gammaCorrection() != null ? cli.gammaCorrection() : base.gammaCorrection();
        double gamma = cli.gamma() != null ? cli.gamma() : base.gamma();
        int symmetry = cli.symmetryLevel() != null ? cli.symmetryLevel() : base.symmetryLevel();

        List<VariationSpec> functions =
                cli.functions() != null ? parser.parseFunctions(cli.functions()) : base.functions();
        List<AffineParams> affineParams =
                cli.affineParams() != null ? parser.parseAffineParams(cli.affineParams()) : base.affineParams();

        return new FlameConfig(
                size, iterations, output, threads, seed, functions, affineParams, gammaCorrection, gamma, symmetry);
    }

    private FlameConfig merge(FlameConfig base, FlameConfig override) {
        if (override == null) {
            return base;
        }
        Size size = override.size() != null ? override.size() : base.size();
        int iterations = override.iterationCount() > 0 ? override.iterationCount() : base.iterationCount();
        String output = override.outputPath() != null && !override.outputPath().isBlank()
                ? override.outputPath()
                : base.outputPath();
        int threads = override.threads() > 0 ? override.threads() : base.threads();
        double seed = override.seed() != 0 ? override.seed() : base.seed();
        List<VariationSpec> functions =
                override.functions() != null && !override.functions().isEmpty()
                        ? override.functions()
                        : base.functions();
        List<AffineParams> affineParams =
                override.affineParams() != null && !override.affineParams().isEmpty()
                        ? override.affineParams()
                        : base.affineParams();
        boolean gammaCorrection = override.gammaCorrection() || base.gammaCorrection();
        double gamma = override.gamma() != 0 ? override.gamma() : base.gamma();
        int symmetry = override.symmetryLevel() > 0 ? override.symmetryLevel() : base.symmetryLevel();

        return new FlameConfig(
                size, iterations, output, threads, seed, functions, affineParams, gammaCorrection, gamma, symmetry);
    }
}
