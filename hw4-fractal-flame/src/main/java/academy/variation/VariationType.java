package academy.variation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Locale;
import java.util.Optional;

/** Supported variation functions. Names follow the CLI/JSON string identifiers. */
public enum VariationType {
    SWIRL("swirl", new double[] {1.0, 0.25, 0.25}),
    HORSESHOE("horseshoe", new double[] {0.25, 1.0, 0.25}),
    SINUSOIDAL("sinusoidal", new double[] {0.25, 0.35, 1.0}),
    SPHERICAL("spherical", new double[] {1.0, 1.0, 0.25}),
    POLAR("polar", new double[] {0.8, 0.25, 1.0});

    private final String id;
    private final double[] color;

    VariationType(String id, double[] color) {
        this.id = id;
        this.color = color;
    }

    @JsonValue
    public String id() {
        return id;
    }

    public double[] color() {
        return color;
    }

    public static Optional<VariationType> from(String raw) {
        if (raw == null) {
            return Optional.empty();
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        for (VariationType type : values()) {
            if (type.id.equals(normalized)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    @JsonCreator
    public static VariationType fromValue(String raw) {
        return from(raw).orElseThrow(() -> new IllegalArgumentException("Unknown variation: " + raw));
    }
}
