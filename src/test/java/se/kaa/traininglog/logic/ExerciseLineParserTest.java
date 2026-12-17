package se.kaa.traininglog.logic;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExerciseLineParserTest {

    @Test
    void parsesSetsByReps() {
        var p = ExerciseLineParser.parseLine("Leg press (77.5kg) 3x10").orElseThrow();
        assertEquals("Leg press (77.5kg)", p.name());
        assertEquals("3", p.sets());
        assertEquals("10", p.reps());
    }

    @Test
    void stripsBulletsAndNumbering() {
        assertEquals("Leg curl", ExerciseLineParser.parseLine("- Leg curl 3×12").orElseThrow().name());
        assertEquals("Calf raises", ExerciseLineParser.parseLine("2. Calf raises 20 reps").orElseThrow().name());
        assertEquals("20", ExerciseLineParser.parseLine("2. Calf raises 20 reps").orElseThrow().reps());
    }

    @Test
    void setsOnlyAndPlainNames() {
        var s = ExerciseLineParser.parseLine("Plank: 2 sets").orElseThrow();
        assertEquals("Plank", s.name());
        assertEquals("2", s.sets());
        var plain = ExerciseLineParser.parseLine("Deep squat hold").orElseThrow();
        assertEquals("Deep squat hold", plain.name());
        assertEquals("", plain.sets());
    }

    @Test
    void skipsEmptyLines() {
        List<ExerciseLineParser.Parsed> rows = ExerciseLineParser.parseAll("Leg press 3x12\n\n  \nLeg curl 3x10");
        assertEquals(2, rows.size());
        assertTrue(ExerciseLineParser.parseLine("   ").isEmpty());
    }
}
