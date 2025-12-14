package academy.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FlameConfig(
        @JsonProperty("size") Size size,
        @JsonProperty("iteration_count") int iterationCount,
        @JsonProperty("output_path") String outputPath,
        @JsonProperty("threads") int threads,
        @JsonProperty("seed") double seed,
        @JsonProperty("functions") List<VariationSpec> functions,
        @JsonProperty("affine_params") List<AffineParams> affineParams,
        @JsonProperty("gamma_correction") boolean gammaCorrection,
        @JsonProperty("gamma") double gamma,
        @JsonProperty("symmetry_level") int symmetryLevel) {

    public static final int DEFAULT_WIDTH = 1920;
    public static final int DEFAULT_HEIGHT = 1080;
    public static final int DEFAULT_ITERATIONS = 2500;
    public static final String DEFAULT_OUTPUT = "result.png";
    public static final int DEFAULT_THREADS = 1;
    public static final double DEFAULT_SEED = 5d;
    public static final boolean DEFAULT_GAMMA_CORRECTION = false;
    public static final double DEFAULT_GAMMA = 2.2d;
    public static final int DEFAULT_SYMMETRY = 1;

    public static FlameConfig defaults() {
        return new FlameConfig(
                new Size(DEFAULT_WIDTH, DEFAULT_HEIGHT),
                DEFAULT_ITERATIONS,
                DEFAULT_OUTPUT,
                DEFAULT_THREADS,
                DEFAULT_SEED,
                List.of(
                        new VariationSpec(academy.variation.VariationType.SWIRL, 1.0),
                        new VariationSpec(academy.variation.VariationType.HORSESHOE, 0.8)),
                List.of(
                        new AffineParams(1.0, 0.0, 0.0, 0.0, 1.0, 0.0),
                        new AffineParams(0.3, 1.0, -0.2, 0.4, 1.0, 1.0)),
                DEFAULT_GAMMA_CORRECTION,
                DEFAULT_GAMMA,
                DEFAULT_SYMMETRY);
    }
}
