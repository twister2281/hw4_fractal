package academy.config;

import static org.assertj.core.api.Assertions.assertThat;

import academy.variation.VariationType;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConfigValidatorTest {
    private final ConfigValidator validator = new ConfigValidator();

    @Test
    void validate_shouldReturnNoErrorsForValidConfig() {
        FlameConfig config = baseConfig();

        assertThat(validator.validate(config)).isEmpty();
    }

    @Test
    void validate_shouldCatchInvalidDimensions() {
        FlameConfig config = new FlameConfig(
                new Size(0, -1),
                10,
                "out.png",
                1,
                1.0,
                List.of(new VariationSpec(VariationType.SWIRL, 1.0)),
                List.of(new AffineParams(1, 0, 0, 0, 1, 0)),
                false,
                2.2,
                1);

        assertThat(validator.validate(config)).anySatisfy(msg -> assertThat(msg).contains("Ширина"));
    }

    @Test
    void validate_shouldRejectMissingFunctionsAndTransforms() {
        FlameConfig config =
                new FlameConfig(new Size(100, 100), 100, "out.png", 1, 1.0, List.of(), List.of(), false, 2.2, 1);

        List<String> errors = validator.validate(config);

        assertThat(errors).anySatisfy(msg -> assertThat(msg).contains("функция трансформации"));
        assertThat(errors).anySatisfy(msg -> assertThat(msg).contains("аффинное преобразование"));
    }

    @Test
    void validate_shouldRejectNonPositiveWeights() {
        FlameConfig config = new FlameConfig(
                new Size(100, 100),
                100,
                "out.png",
                1,
                1.0,
                List.of(new VariationSpec(VariationType.SWIRL, 0)),
                List.of(new AffineParams(1, 0, 0, 0, 1, 0)),
                false,
                2.2,
                1);

        assertThat(validator.validate(config)).anySatisfy(msg -> assertThat(msg).contains("Веса функций"));
    }

    @Test
    void validate_shouldRejectInvalidGammaAndSymmetry() {
        FlameConfig config = new FlameConfig(
                new Size(100, 100),
                100,
                "out.png",
                1,
                1.0,
                List.of(new VariationSpec(VariationType.SWIRL, 1.0)),
                List.of(new AffineParams(1, 0, 0, 0, 1, 0)),
                true,
                0.0,
                0);

        List<String> errors = validator.validate(config);

        assertThat(errors).anySatisfy(msg -> assertThat(msg).contains("Гамма"));
        assertThat(errors).anySatisfy(msg -> assertThat(msg).contains("симметр"));
    }

    private FlameConfig baseConfig() {
        return new FlameConfig(
                new Size(64, 64),
                500,
                "out.png",
                2,
                42.0,
                List.of(new VariationSpec(VariationType.SWIRL, 1.0), new VariationSpec(VariationType.HORSESHOE, 0.8)),
                List.of(new AffineParams(1, 0, 0, 0, 1, 0)),
                false,
                2.2,
                1);
    }
}
