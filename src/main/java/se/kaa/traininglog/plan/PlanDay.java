package se.kaa.traininglog.plan;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** "Day 1 — Arms + Shoulders + Back". The part after the dash is the session name used in the log. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PlanDay(String title, String sub, List<PlanGroup> groups) {

    @JsonIgnore
    public String shortLabel() {
        int i = title.indexOf(" — ");
        return i < 0 ? title : title.substring(0, i);
    }

    @JsonIgnore
    public String sessionName() {
        int i = title.indexOf(" — ");
        return i < 0 ? title : title.substring(i + 3);
    }
}
