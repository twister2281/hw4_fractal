package academy.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.variation.VariationType;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConfigParserTest {
    private final ConfigParser parser = new ConfigParser();

    @Test
    void parseFunctions_shouldReturnSpecsWithTypesAndWeights() {
        List<VariationSpec> specs = parser.parseFunctions("swirl:1.0,horseshoe:0.5");

        assertThat(specs).hasSize(2);
        assertThat(specs.get(0).type()).isEqualTo(VariationType.SWIRL);
        assertThat(specs.get(0).weight()).isEqualTo(1.0);
        assertThat(specs.get(1).type()).isEqualTo(VariationType.HORSESHOE);
        assertThat(specs.get(1).weight()).isEqualTo(0.5);
    }

    @Test
    void parseFunctions_shouldFailOnUnknownFunction() {
        assertThatThrownBy(() -> parser.parseFunctions("unknown:1.0"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Неизвестная функция");
    }

    @Test
    void parseFunctions_shouldFailOnMalformedPair() {
        assertThatThrownBy(() -> parser.parseFunctions("swirl-1.0"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("формате");
    }

    @Test
    void parseAffineParams_shouldParseList() {
        List<AffineParams> params = parser.parseAffineParams("1,0,0,0,1,0/0.5,0,0,0.5,0,0");

        assertThat(params).hasSize(2);
        assertThat(params.get(0)).isEqualTo(new AffineParams(1.0, 0.0, 0.0, 0.0, 1.0, 0.0));
        assertThat(params.get(1)).isEqualTo(new AffineParams(0.5, 0.0, 0.0, 0.5, 0.0, 0.0));
    }

    @Test
    void parseAffineParams_shouldFailOnBadNumbers() {
        assertThatThrownBy(() -> parser.parseAffineParams("1,0,0,0,1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("6 чисел");
    }
}
