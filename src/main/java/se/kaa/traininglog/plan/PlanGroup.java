package se.kaa.traininglog.plan;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PlanGroup(String label, List<PlanItem> items) {
}
