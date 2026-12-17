package se.kaa.traininglog.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import se.kaa.traininglog.domain.ChecklistEntryRepository;
import se.kaa.traininglog.domain.TrainingSession;
import se.kaa.traininglog.plan.PlanItem;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ChecklistFlowTest {

    @Autowired ChecklistService checklist;
    @Autowired TrainingService training;
    @Autowired ChecklistEntryRepository entries;
    @Autowired Today today;
    @Autowired WeightService weights;

    @BeforeEach
    void fixDate() {
        ZoneId zone = ZoneId.of("Europe/Stockholm");
        today.useClock(Clock.fixed(LocalDate.of(2026, 12, 15).atStartOfDay(zone).plusHours(18).toInstant(), zone));
        entries.deleteAll();
    }

    @Test
    void seedIsImportedReadOnly() {
        assertTrue(training.all().size() >= 39);
        TrainingSession dec9 = training.on(LocalDate.of(2026, 12, 9)).getFirst();
        assertEquals("Legs + Glutes + Chest", dec9.getName());
        assertFalse(training.canDelete(dec9));
    }

    @Test
    void tickEditAndSaveWritesTodaysSession() {
        PlanItem legPress = checklist.items(1).stream().filter(i -> i.name().equals("Leg press")).findFirst().orElseThrow();
        PlanItem calves = checklist.items(1).stream().filter(i -> i.name().equals("Calf raises")).findFirst().orElseThrow();
        checklist.setDone(1, legPress, true);
        checklist.setField(1, legPress, ChecklistService.Field.REPS, "9");
        checklist.setDone(1, calves, true);
        assertEquals(2, checklist.doneCount(1));

        assertEquals(2, checklist.saveSession(1));
        TrainingSession saved = training.find("chk-2026-12-15-day2").orElseThrow();
        assertEquals("Leg press (77.5kg)", saved.getExercises().getFirst().getName());
        assertEquals("9", saved.getExercises().getFirst().getReps());

        // Saving again rewrites the same session instead of adding a second one.
        checklist.setDone(1, calves, false);
        assertEquals(1, checklist.saveSession(1));
        assertEquals(1, training.find("chk-2026-12-15-day2").orElseThrow().getExercises().size());
        training.delete(training.find("chk-2026-12-15-day2").orElseThrow());
    }

    @Test
    void swapUsesTheAlternativesName() {
        PlanItem lp = checklist.items(1).stream().filter(i -> i.name().equals("Leg press")).findFirst().orElseThrow();
        var alt = checklist.alternativesFor(lp).getFirst();
        checklist.swap(1, lp, alt.name());
        checklist.setDone(1, lp, true);
        var st = checklist.state(1, lp, checklist.todaysEntries(1), training.all());
        assertEquals(alt.name(), st.alt());
        assertEquals(alt.name(), st.base());
        checklist.clearToday(1);
        assertEquals(0, checklist.doneCount(1));
    }

    @Test
    void firstWeighInIsSeededAndSameDayReplaces() {
        assertEquals(74.5, weights.on(LocalDate.of(2026, 12, 9)).orElseThrow().getKg());
        weights.log(LocalDate.of(2026, 12, 15), 74.2, "");
        weights.log(LocalDate.of(2026, 12, 15), 74.0, "morning");
        assertEquals(74.0, weights.on(LocalDate.of(2026, 12, 15)).orElseThrow().getKg());
        assertEquals(-0.5, weights.summary().orElseThrow().sinceLast());
        weights.delete(weights.on(LocalDate.of(2026, 12, 15)).orElseThrow());
    }
}
