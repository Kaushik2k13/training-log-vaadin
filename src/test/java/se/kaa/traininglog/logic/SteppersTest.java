package se.kaa.traininglog.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SteppersTest {

    @Test
    void kgMovesInHalfPlates() {
        assertEquals("15", Steppers.stepKg("12.5", 1));
        assertEquals("10", Steppers.stepKg("12,5", -1));
        assertEquals("2.5", Steppers.stepKg("", 1));
        assertEquals("", Steppers.stepKg("2.5", -1));
        assertEquals("", Steppers.stepKg("1", -1));
        assertEquals("80", Steppers.stepKg("77.5", 1));
    }

    @Test
    void setsNeverGoBelowZero() {
        assertEquals("4", Steppers.stepInt("3", 1));
        assertEquals("", Steppers.stepInt("1", -1));
        assertEquals("1", Steppers.stepInt("x", 1));
    }

    @Test
    void repsUnderstandRangesClocksAndSeconds() {
        assertEquals("10", Steppers.stepReps("8-10", 1));
        assertEquals("8", Steppers.stepReps("8-10", -1));
        assertEquals("1:35", Steppers.stepReps("1:30", 1));
        assertEquals("0:55", Steppers.stepReps("1:00", -1));
        assertEquals("30s", Steppers.stepReps("25s", 1));
        assertEquals("11/leg", Steppers.stepReps("10/leg", 1));
        assertEquals("31s/side", Steppers.stepReps("30s/side", 1));
        assertEquals("11 min", Steppers.stepReps("10 min", 1));
        assertEquals("1", Steppers.stepReps("", 1));
        assertEquals("", Steppers.stepReps("", -1));
        assertEquals("max", Steppers.stepReps("max", 1));
    }
}
