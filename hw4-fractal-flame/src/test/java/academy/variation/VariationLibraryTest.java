package academy.variation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import academy.render.Point;
import org.junit.jupiter.api.Test;

class VariationLibraryTest {

    @Test
    void swirlShouldRotatePointBasedOnRadiusSquared() {
        VariationFunction swirl = VariationLibrary.forType(VariationType.SWIRL);

        Point result = swirl.apply(new Point(1.0, 0.0));

        assertThat(result.x()).isCloseTo(0.84, within(1e-2));
        assertThat(result.y()).isCloseTo(0.54, within(1e-2));
    }

    @Test
    void horseshoeShouldKeepCoordinatesFinite() {
        VariationFunction horseshoe = VariationLibrary.forType(VariationType.HORSESHOE);

        Point result = horseshoe.apply(new Point(0.5, -0.5));

        assertThat(result.x()).isFinite();
        assertThat(result.y()).isFinite();
    }
}
