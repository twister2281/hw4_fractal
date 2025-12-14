package academy.variation;

import academy.render.Point;
import java.util.EnumMap;
import java.util.Map;

public final class VariationLibrary {
    private static final double EPS = 1e-9;
    private static final Map<VariationType, VariationFunction> FUNCTIONS = new EnumMap<>(VariationType.class);

    static {
        FUNCTIONS.put(VariationType.SWIRL, point -> {
            double r2 = point.x() * point.x() + point.y() * point.y();
            double sin = Math.sin(r2);
            double cos = Math.cos(r2);
            double x = point.x() * sin - point.y() * cos;
            double y = point.x() * cos + point.y() * sin;
            return new Point(x, y);
        });
        FUNCTIONS.put(VariationType.HORSESHOE, point -> {
            double r = Math.hypot(point.x(), point.y()) + EPS;
            double x = (point.x() - point.y()) * (point.x() + point.y()) / r;
            double y = 2 * point.x() * point.y() / r;
            return new Point(x, y);
        });
        FUNCTIONS.put(VariationType.SINUSOIDAL, point -> new Point(Math.sin(point.x()), Math.sin(point.y())));
        FUNCTIONS.put(VariationType.SPHERICAL, point -> {
            double r2 = point.x() * point.x() + point.y() * point.y() + EPS;
            return new Point(point.x() / r2, point.y() / r2);
        });
        FUNCTIONS.put(VariationType.POLAR, point -> {
            double r = Math.hypot(point.x(), point.y()) + EPS;
            double theta = Math.atan2(point.y(), point.x());
            double x = theta / Math.PI;
            double y = r - 1;
            return new Point(x, y);
        });
    }

    private VariationLibrary() {}

    public static VariationFunction forType(VariationType type) {
        VariationFunction function = FUNCTIONS.get(type);
        if (function == null) {
            throw new IllegalArgumentException("Unsupported variation: " + type);
        }
        return function;
    }
}
