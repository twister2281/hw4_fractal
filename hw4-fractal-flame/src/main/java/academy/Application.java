package academy;

import academy.config.CliOptions;
import academy.config.ConfigLoader;
import academy.config.ConfigParser;
import academy.config.ConfigValidator;
import academy.config.FlameConfig;
import academy.render.FlameRenderer;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "Фрактальное пламя",
        version = "1.0",
        mixinStandardHelpOptions = true,
        description = "Генерация изображения фрактального пламени через CLI или JSON-конфиг.")
public class Application implements Runnable {
    private static final Logger LOGGER = LoggerFactory.getLogger(Application.class);

    @Option(
            names = {"-w", "--width"},
            description = "Ширина изображения в пикселях")
    Integer width;

    @Option(
            names = {"-h", "--height"},
            description = "Высота изображения в пикселях")
    Integer height;

    @Option(
            names = {"-i", "--iteration-count"},
            description = "Количество итераций генерации")
    Integer iterationCount;

    @Option(
            names = {"-o", "--output-path"},
            description = "Путь к PNG-выходу")
    String outputPath;

    @Option(
            names = {"-t", "--threads"},
            description = "Количество рабочих потоков")
    Integer threads;

    @Option(
            names = {"--seed"},
            description = "Стартовое значение RNG")
    Double seed;

    @Option(
            names = {"-f", "--functions"},
            description = "Функции трансформации в формате <имя>:<вес>,<имя>:<вес>")
    String functions;

    @Option(
            names = {"-ap", "--affine-params"},
            description = "Аффинные преобразования: a,b,c,d,e,f/a2,b2,c2,d2,e2,f2 (через /)")
    String affineParams;

    @Option(
            names = {"-c", "--config"},
            description = "Путь к JSON-конфигу")
    private File configPath;

    @Option(
            names = {"-g", "--gamma-correction"},
            description = "Включить гамма-коррекцию")
    Boolean gammaCorrection;

    @Option(
            names = {"--gamma"},
            description = "Значение гаммы")
    Double gamma;

    @Option(
            names = {"-s", "--symmetry-level"},
            description = "Уровень симметрии (копий вращения, >=1)")
    Integer symmetryLevel;

    public static void main(String[] args) {
        CommandLine cmd = new CommandLine(new Application());
        cmd.setUnmatchedArgumentsAllowed(true);
        int exitCode = cmd.execute(filterArgs(args));
        System.exit(exitCode);
    }

    private static String[] filterArgs(String[] args) {
        return java.util.Arrays.stream(args)
                .filter(a -> !a.startsWith("-Dlog4j2.level"))
                .toArray(String[]::new);
    }

    @Override
    public void run() {
        var loader = new ConfigLoader(
                new ObjectMapper().findAndRegisterModules(), new ConfigParser(), new ConfigValidator());
        FlameConfig config = loader.load(configPath, toCliOptions());
        LOGGER.atInfo().addKeyValue("config", config).log("Запуск рендера");

        FlameRenderer renderer = new FlameRenderer(config);
        renderer.renderToFile();
        LOGGER.info("Готово. Изображение сохранено в {}", config.outputPath());
    }

    private CliOptions toCliOptions() {
        return new CliOptions(
                width,
                height,
                iterationCount,
                outputPath,
                threads,
                seed,
                functions,
                affineParams,
                gammaCorrection,
                gamma,
                symmetryLevel);
    }
}
