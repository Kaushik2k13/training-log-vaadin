package se.kaa.traininglog;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.ZoneId;

@ConfigurationProperties(prefix = "traininglog")
public record TrainingLogProperties(String zone, Integer gymGoal, Integer boulderGoal) {

    public TrainingLogProperties {
        if (zone == null || zone.isBlank()) zone = "Europe/Stockholm";
        if (gymGoal == null) gymGoal = 2;
        if (boulderGoal == null) boulderGoal = 1;
    }

    public ZoneId zoneId() {
        return ZoneId.of(zone);
    }
}
