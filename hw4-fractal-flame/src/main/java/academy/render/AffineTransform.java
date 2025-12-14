package academy.render;

import academy.config.AffineParams;

public record AffineTransform(double a, double b, double c, double d, double e, double f) {
    public static AffineTransform from(AffineParams params) {
        return new AffineTransform(params.a(), params.b(), params.c(), params.d(), params.e(), params.f());
    }

    public Point apply(Point p) {
        double x = a * p.x() + b * p.y() + c;
        double y = d * p.x() + e * p.y() + f;
        return new Point(x, y);
    }
}
