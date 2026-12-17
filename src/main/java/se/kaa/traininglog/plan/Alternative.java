package se.kaa.traininglog.plan;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** A same-muscle swap for a plan item (other kit or grip). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Alternative(@JsonProperty("n") String name, String sets, String reps, String why) {
}
