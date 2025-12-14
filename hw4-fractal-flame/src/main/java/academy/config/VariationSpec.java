package academy.config;

import academy.variation.VariationType;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public record VariationSpec(VariationType type, double weight) {
    @JsonCreator
    public VariationSpec(
            @JsonProperty(value = "name", required = true) VariationType type,
            @JsonProperty(value = "weight", required = true) double weight) {
        this.type = type;
        this.weight = weight;
    }
}
