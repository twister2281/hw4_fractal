package academy.variation;

import academy.render.Point;

@FunctionalInterface
public interface VariationFunction {
    Point apply(Point point);
}
