package academy.config;

import academy.variation.VariationType;
import java.util.ArrayList;
import java.util.List;

public class ConfigParser {
    public List<VariationSpec> parseFunctions(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        String[] parts = raw.split(",");
        List<VariationSpec> result = new ArrayList<>();
        for (String part : parts) {
            String[] pieces = part.trim().split(":");
            if (pieces.length != 2) {
                throw new IllegalArgumentException("Функция должна быть в формате <имя>:<вес>, получено: " + part);
            }
            VariationType type = VariationType.from(pieces[0])
                    .orElseThrow(() -> new IllegalArgumentException("Неизвестная функция: " + pieces[0]));
            double weight;
            try {
                weight = Double.parseDouble(pieces[1]);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Некорректный вес функции: " + part, ex);
            }
            result.add(new VariationSpec(type, weight));
        }
        return List.copyOf(result);
    }

    public List<AffineParams> parseAffineParams(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        String[] transforms = raw.split("/");
        List<AffineParams> result = new ArrayList<>();
        for (String transform : transforms) {
            String[] numbers = transform.trim().split(",");
            if (numbers.length != 6) {
                throw new IllegalArgumentException(
                        "Аффинные параметры должны содержать 6 чисел через запятую: " + transform);
            }
            try {
                double a = Double.parseDouble(numbers[0]);
                double b = Double.parseDouble(numbers[1]);
                double c = Double.parseDouble(numbers[2]);
                double d = Double.parseDouble(numbers[3]);
                double e = Double.parseDouble(numbers[4]);
                double f = Double.parseDouble(numbers[5]);
                result.add(new AffineParams(a, b, c, d, e, f));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Некорректное число в аффинных параметрах: " + transform, ex);
            }
        }
        return List.copyOf(result);
    }

    public String normalizeOutput(String output) {
        return output == null || output.isBlank() ? FlameConfig.DEFAULT_OUTPUT : output.trim();
    }

    public int normalizeThreads(Integer threads) {
        return threads == null ? FlameConfig.DEFAULT_THREADS : threads;
    }

    public int normalizeIterations(Integer iterationCount) {
        return iterationCount == null ? FlameConfig.DEFAULT_ITERATIONS : iterationCount;
    }

    public Size normalizeSize(Integer width, Integer height) {
        int w = width == null ? FlameConfig.DEFAULT_WIDTH : width;
        int h = height == null ? FlameConfig.DEFAULT_HEIGHT : height;
        return new Size(w, h);
    }

    public double normalizeSeed(Double seed) {
        return seed == null ? FlameConfig.DEFAULT_SEED : seed;
    }

    public boolean normalizeGamma(Boolean gammaCorrection) {
        return gammaCorrection == null ? FlameConfig.DEFAULT_GAMMA_CORRECTION : gammaCorrection;
    }

    public double normalizeGammaValue(Double gamma) {
        return gamma == null ? FlameConfig.DEFAULT_GAMMA : gamma;
    }

    public int normalizeSymmetry(Integer symmetryLevel) {
        return symmetryLevel == null ? FlameConfig.DEFAULT_SYMMETRY : symmetryLevel;
    }
}
