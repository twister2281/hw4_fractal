package academy.render;

public class Histogram {
    private final int width;
    private final int height;
    private final double[] hits;
    private final double[] r;
    private final double[] g;
    private final double[] b;

    public Histogram(int width, int height) {
        this.width = width;
        this.height = height;
        int size = width * height;
        this.hits = new double[size];
        this.r = new double[size];
        this.g = new double[size];
        this.b = new double[size];
    }

    public void add(int x, int y, double cr, double cg, double cb) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return;
        }
        int idx = y * width + x;
        hits[idx] += 1.0;
        r[idx] += cr;
        g[idx] += cg;
        b[idx] += cb;
    }

    public void addWeighted(int x, int y, double weight, double cr, double cg, double cb) {
        // Fast bounds check - most points are in bounds
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return;
        }
        int idx = y * width + x;
        // Optimized: multiply weight once, reuse for all channels
        double wcr = weight * cr;
        double wcg = weight * cg;
        double wcb = weight * cb;
        hits[idx] += weight;
        r[idx] += wcr;
        g[idx] += wcg;
        b[idx] += wcb;
    }

    public void merge(Histogram other) {
        for (int i = 0; i < hits.length; i++) {
            hits[i] += other.hits[i];
            r[i] += other.r[i];
            g[i] += other.g[i];
            b[i] += other.b[i];
        }
    }

    public double maxHit() {
        // Optimized: use simple loop with direct comparison
        double max = 0.0;
        for (double hit : hits) {
            if (hit > max) {
                max = hit;
            }
        }
        return max;
    }

    public double[] hits() {
        return hits;
    }

    public double[] r() {
        return r;
    }

    public double[] g() {
        return g;
    }

    public double[] b() {
        return b;
    }
}
