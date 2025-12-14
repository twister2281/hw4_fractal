package academy.config;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public record AffineParams(double a, double b, double c, double d, double e, double f) {
    @JsonCreator
    public AffineParams(
            @JsonProperty(value = "a", required = true) double a,
            @JsonProperty(value = "b", required = true) double b,
            @JsonProperty(value = "c", required = true) double c,
            @JsonProperty(value = "d", required = true) double d,
            @JsonProperty(value = "e", required = true) double e,
            @JsonProperty(value = "f", required = true) double f) {
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
        this.e = e;
        this.f = f;
    }
}
