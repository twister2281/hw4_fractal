package academy.render;

import static org.assertj.core.api.Assertions.assertThat;

import academy.config.AffineParams;
import academy.config.FlameConfig;
import academy.config.Size;
import academy.config.VariationSpec;
import academy.variation.VariationType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class FlameRendererTest {

    @Test
    void renderToFile_shouldProducePngWithContent() throws IOException {
        Path output = Files.createTempFile("flame", ".png");
        FlameConfig config = new FlameConfig(
                new Size(96, 64),
                800,
                output.toString(),
                2,
                42.0,
                List.of(new VariationSpec(VariationType.SWIRL, 1.0), new VariationSpec(VariationType.HORSESHOE, 0.8)),
                List.of(new AffineParams(1, 0, 0, 0, 1, 0)),
                false,
                2.2,
                1);

        new FlameRenderer(config).renderToFile();

        assertThat(Files.exists(output)).isTrue();
        byte[] bytes = Files.readAllBytes(output);
        assertThat(bytes.length).isGreaterThan(32);
        assertThat(Arrays.copyOf(bytes, 8)).containsExactly((byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A);
    }
}
