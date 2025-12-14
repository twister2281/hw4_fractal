package academy.render;

import academy.config.FlameConfig;
import academy.config.VariationSpec;
import academy.variation.VariationFunction;
import academy.variation.VariationLibrary;
import academy.variation.VariationType;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.random.RandomGenerator;
import javax.imageio.ImageIO;

public class FlameRenderer {
    private static final double VIEWPORT = 3.0; // world size used for projection

    private final FlameConfig config;
    private final List<AffineTransform> affines;
    private final List<WeightedVariation> variations;

    public FlameRenderer(FlameConfig config) {
        this.config = config;
        this.affines = config.affineParams().stream().map(AffineTransform::from).toList();
        this.variations = buildVariations(config.functions());
    }

    public void renderToFile() {
        BufferedImage image = render();
        Path output = Path.of(config.outputPath());
        try {
            Path parent = output.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            ImageIO.write(image, "png", output.toFile());
        } catch (IOException e) {
            throw new RuntimeException("Не удалось записать результат в " + output, e);
        }
    }

    public BufferedImage render() {
        Histogram histogram = computeHistogram();
        BufferedImage image = toImage(histogram);
        // Smoothing disabled - it was making colors white
        // Anti-aliasing in plot() already provides excellent quality without color issues
        return image;
    }

    private Histogram computeHistogram() {
        int width = config.size().width();
        int height = config.size().height();
        Histogram combined = new Histogram(width, height);

        ExecutorService executor = Executors.newFixedThreadPool(config.threads());
        List<Future<Histogram>> tasks = new ArrayList<>();
        int totalIterations = config.iterationCount();
        int threads = config.threads();
        int base = totalIterations / threads;
        int remainder = totalIterations % threads;
        SplittableRandom seeder = new SplittableRandom(seedToLong(config.seed()));

        for (int i = 0; i < threads; i++) {
            int iterations = base + (i < remainder ? 1 : 0);
            long seed = seeder.nextLong();
            tasks.add(executor.submit(() -> runWorker(iterations, width, height, seed)));
        }

        for (Future<Histogram> task : tasks) {
            try {
                combined.merge(task.get());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Оборвано во время рендера", e);
            } catch (ExecutionException e) {
                throw new RuntimeException("Ошибка в процессе рендера", e.getCause());
            }
        }

        shutdown(executor);
        return combined;
    }

    private Histogram runWorker(int iterations, int width, int height, long seed) {
        Histogram histogram = new Histogram(width, height);
        RandomGenerator rng = new SplittableRandom(seed);
        Point point = new Point(0.0, 0.0);
        double cr = 0.5, cg = 0.5, cb = 0.5;
        int warmup = Math.max(20, Math.min(100, iterations / 10));
        
        // Pre-compute blend factors for optimization
        double blendFactor = 0.6;
        double invBlendFactor = 1.0 - blendFactor;

        for (int i = 0; i < iterations + warmup; i++) {
            AffineTransform affine = randomAffine(rng);
            point = affine.apply(point);

            WeightedVariation var = randomVariation(rng);
            point = var.function().apply(point);

            // Optimized color blending - reuse computed values
            double[] color = var.color();
            cr = invBlendFactor * cr + blendFactor * color[0];
            cg = invBlendFactor * cg + blendFactor * color[1];
            cb = invBlendFactor * cb + blendFactor * color[2];

            if (i >= warmup && point.isFinite()) {
                plotWithSymmetry(histogram, point, cr, cg, cb);
            }
        }
        return histogram;
    }

    private void plotWithSymmetry(Histogram histogram, Point point, double cr, double cg, double cb) {
        int sym = Math.max(1, config.symmetryLevel());
        if (sym == 1) {
            plot(histogram, point, cr, cg, cb);
            return;
        }
        // Pre-compute symmetry transformations for better cache locality
        double angleStep = 2 * Math.PI / sym;
        double px = point.x();
        double py = point.y();
        for (int i = 0; i < sym; i++) {
            double angle = i * angleStep;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            // Optimized rotation: reuse point coordinates
            double x = px * cos - py * sin;
            double y = px * sin + py * cos;
            plot(histogram, new Point(x, y), cr, cg, cb);
        }
    }

    private void plot(Histogram histogram, Point p, double cr, double cg, double cb) {
        int width = config.size().width();
        int height = config.size().height();
        // Optimized: compute normalized coordinates once
        double xNorm = (p.x() / VIEWPORT) + 0.5;
        double yNorm = (p.y() / VIEWPORT) + 0.5;
        
        // Fast bounds check before expensive calculations
        if (xNorm < 0 || xNorm >= 1.0 || yNorm < 0 || yNorm >= 1.0) {
            return;
        }
        
        // Anti-aliasing: distribute point across neighboring pixels for smoother rendering
        double xExact = xNorm * (width - 1);
        double yExact = yNorm * (height - 1);
        int x0 = (int) xExact; // Faster than Math.floor for positive numbers
        int y0 = (int) yExact;
        double fx = xExact - x0;
        double fy = yExact - y0;
        
        // Optimized bilinear interpolation weights
        double w1 = 1.0 - fx;
        double w2 = 1.0 - fy;
        double w00 = w1 * w2;
        double w01 = w1 * fy;
        double w10 = fx * w2;
        double w11 = fx * fy;
        
        // Add weighted contributions to neighboring pixels
        // Bounds checking is done inside addWeighted, but we already checked above
        histogram.addWeighted(x0, y0, w00, cr, cg, cb);
        histogram.addWeighted(x0, y0 + 1, w01, cr, cg, cb);
        histogram.addWeighted(x0 + 1, y0, w10, cr, cg, cb);
        histogram.addWeighted(x0 + 1, y0 + 1, w11, cr, cg, cb);
    }

    private AffineTransform randomAffine(RandomGenerator rng) {
        int idx = rng.nextInt(affines.size());
        return affines.get(idx);
    }

    private WeightedVariation randomVariation(RandomGenerator rng) {
        // Binary search for optimal O(log n) lookup instead of O(n)
        double pick = rng.nextDouble() * variations.get(variations.size() - 1).cumulativeWeight();
        int left = 0;
        int right = variations.size() - 1;
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (pick <= variations.get(mid).cumulativeWeight()) {
                right = mid;
            } else {
                left = mid + 1;
            }
        }
        return variations.get(left);
    }

    private BufferedImage toImage(Histogram histogram) {
        int width = config.size().width();
        int height = config.size().height();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        double[] hits = histogram.hits();
        double[] rs = histogram.r();
        double[] gs = histogram.g();
        double[] bs = histogram.b();
        double max = Math.max(1e-9, histogram.maxHit());

        // Pre-compute constants outside the loop
        double logMax = Math.log1p(max);
        double minHits = max * 0.0001;
        double invGamma = config.gammaCorrection() ? 1.0 / config.gamma() : 1.0;
        boolean useGamma = config.gammaCorrection();

        // Optimized: process pixels in row-major order for better cache locality
        for (int y = 0; y < height; y++) {
            int rowOffset = y * width;
            for (int x = 0; x < width; x++) {
                int idx = rowOffset + x;
                double hit = hits[idx];
                
                // Fast path for empty pixels
                if (hit <= minHits) {
                    image.setRGB(x, y, 0);
                    continue;
                }
                
                // Optimized density calculation
                double density = Math.log1p(hit) / logMax;
                
                // Optimized color extraction (avoid division in loop)
                double invHit = 1.0 / hit;
                double r = rs[idx] * invHit;
                double g = gs[idx] * invHit;
                double b = bs[idx] * invHit;
                
                // Apply gamma correction if enabled
                double brightness = useGamma ? Math.pow(density, invGamma) : density;
                brightness = Math.min(1.0, brightness);
                
                // Optimized color calculation with direct integer conversion
                int ir = (int) Math.round(brightness * r * 255.0);
                int ig = (int) Math.round(brightness * g * 255.0);
                int ib = (int) Math.round(brightness * b * 255.0);
                
                // Clamp to valid range
                if (ir < 0) ir = 0; else if (ir > 255) ir = 255;
                if (ig < 0) ig = 0; else if (ig > 255) ig = 255;
                if (ib < 0) ib = 0; else if (ib > 255) ib = 255;
                
                image.setRGB(x, y, (ir << 16) | (ig << 8) | ib);
            }
        }
        return image;
    }

    @SuppressWarnings("unused")
    private int clamp255(double v) {
        int value = (int) Math.round(v * 255.0);
        if (value < 0) {
            return 0;
        }
        if (value > 255) {
            return 255;
        }
        return value;
    }

    private BufferedImage smoothImage(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage smoothed = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        
        // Light Gaussian-like smoothing kernel (3x3) for noise reduction
        // Only apply to colored pixels to preserve color intensity
        double[][] kernel = {
            {0.05, 0.1, 0.05},
            {0.1,  0.4, 0.1},
            {0.05, 0.1, 0.05}
        };
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int originalRgb = image.getRGB(x, y);
                int originalR = (originalRgb >> 16) & 0xFF;
                int originalG = (originalRgb >> 8) & 0xFF;
                int originalB = originalRgb & 0xFF;
                
                // Skip smoothing for black pixels to preserve color intensity
                if (originalR == 0 && originalG == 0 && originalB == 0) {
                    smoothed.setRGB(x, y, originalRgb);
                    continue;
                }
                
                double rSum = 0.0, gSum = 0.0, bSum = 0.0;
                double weightSum = 0.0;
                
                // Apply kernel only to colored pixels
                for (int ky = -1; ky <= 1; ky++) {
                    for (int kx = -1; kx <= 1; kx++) {
                        int px = x + kx;
                        int py = y + ky;
                        
                        if (px >= 0 && px < width && py >= 0 && py < height) {
                            int rgb = image.getRGB(px, py);
                            int r = (rgb >> 16) & 0xFF;
                            int g = (rgb >> 8) & 0xFF;
                            int b = rgb & 0xFF;
                            
                            // Only include colored pixels in smoothing
                            if (r > 0 || g > 0 || b > 0) {
                                double weight = kernel[ky + 1][kx + 1];
                                rSum += r * weight;
                                gSum += g * weight;
                                bSum += b * weight;
                                weightSum += weight;
                            }
                        }
                    }
                }
                
                if (weightSum > 0.1) { // Minimum weight threshold
                    // Preserve color saturation by using weighted average
                    // but don't let it become too bright (white)
                    double avgR = rSum / weightSum;
                    double avgG = gSum / weightSum;
                    double avgB = bSum / weightSum;
                    
                    // Blend with original to preserve color intensity
                    double blend = 0.7; // 70% smoothed, 30% original
                    int r = clamp255(blend * avgR + (1.0 - blend) * originalR);
                    int g = clamp255(blend * avgG + (1.0 - blend) * originalG);
                    int b = clamp255(blend * avgB + (1.0 - blend) * originalB);
                    
                    smoothed.setRGB(x, y, (r << 16) | (g << 8) | b);
                } else {
                    smoothed.setRGB(x, y, originalRgb);
                }
            }
        }
        
        return smoothed;
    }

    private List<WeightedVariation> buildVariations(List<VariationSpec> specs) {
        List<WeightedVariation> result = new ArrayList<>();
        double cumulative = 0.0;
        for (VariationSpec spec : specs) {
            VariationFunction function = VariationLibrary.forType(spec.type());
            cumulative += spec.weight();
            double[] color = spec.type().color();
            result.add(new WeightedVariation(spec.type(), function, color, spec.weight(), cumulative));
        }
        return List.copyOf(result);
    }

    private void shutdown(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private long seedToLong(double seed) {
        return Double.doubleToLongBits(seed);
    }

    private record WeightedVariation(
            VariationType type, VariationFunction function, double[] color, double weight, double cumulativeWeight) {}
}
