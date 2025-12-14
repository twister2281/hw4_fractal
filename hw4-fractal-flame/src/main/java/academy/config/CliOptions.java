package academy.config;

public record CliOptions(
        Integer width,
        Integer height,
        Integer iterationCount,
        String outputPath,
        Integer threads,
        Double seed,
        String functions,
        String affineParams,
        Boolean gammaCorrection,
        Double gamma,
        Integer symmetryLevel) {}
