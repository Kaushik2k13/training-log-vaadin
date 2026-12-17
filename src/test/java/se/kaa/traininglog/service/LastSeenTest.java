package se.kaa.traininglog.service;

import org.junit.jupiter.api.Test;
import se.kaa.traininglog.domain.ExerciseLine;
import se.kaa.traininglog.domain.TrainingSession;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LastSeenTest {

    private static TrainingSession s(String date, String... names) {
        return new TrainingSession("t-" + date, LocalDate.parse(date), "Legs", "", TrainingSession.Source.SEED,
                java.util.Arrays.stream(names).map(n -> new ExerciseLine(n, "3", "10")).toList());
    }

    @Test
    void latestHitsAndDedupedTrail() {
        List<TrainingSession> newestFirst = List.of(
                s("2026-12-09", "Leg press (77.5kg)"),
                s("2026-12-02", "Leg press (77.5kg)"),
                s("2026-11-26", "Leg press (73kg)"),
                s("2026-11-18", "Leg press (68.5kg)"),
                s("2026-11-11", "Leg press (64kg)"),
                s("2026-11-03", "Leg press (55kg)"),
                s("2026-10-30", "Leg curl (40kg)"));
        var last = TrainingService.lastFor(Pattern.compile("^leg press", Pattern.CASE_INSENSITIVE), newestFirst);
        assertEquals(6, last.hits());
        assertEquals(LocalDate.of(2026, 12, 9), last.latestSession().getDate());
        assertEquals(List.of("64", "68.5", "73", "77.5"), last.trail());
    }
}
