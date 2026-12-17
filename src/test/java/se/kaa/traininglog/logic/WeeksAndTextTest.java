package se.kaa.traininglog.logic;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeeksAndTextTest {

    @Test
    void weekStartsMonday() {
        var w = Weeks.weekOf(LocalDate.of(2026, 12, 9));
        assertEquals(LocalDate.of(2026, 12, 7), w.getFirst());
        assertEquals(LocalDate.of(2026, 12, 13), w.getLast());
        assertEquals(50, Weeks.isoWeek(LocalDate.of(2026, 12, 9)));
    }

    @Test
    void streakIgnoresAnUnfinishedCurrentWeek() {
        LocalDate today = LocalDate.of(2026, 12, 9);
        Set<LocalDate> gym = Set.of(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2),   // last week: 2
                LocalDate.of(2026, 11, 25), LocalDate.of(2026, 11, 26), // week before: 2
                LocalDate.of(2026, 11, 17));                            // 3 weeks ago: 1 → breaks
        assertEquals(2, Weeks.streak(today, gym, 2));
        assertEquals(3, Weeks.streak(today, union(gym, LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 9)), 2));
    }

    private static Set<LocalDate> union(Set<LocalDate> a, LocalDate... more) {
        var s = new java.util.HashSet<>(a);
        s.addAll(java.util.List.of(more));
        return s;
    }

    @Test
    void weightsAndNames() {
        assertEquals(new Text.Weight("15", true), Text.weightIn("Lateral raises (15kg each)"));
        assertEquals(Text.Weight.NONE, Text.weightIn("Plank"));
        assertEquals("Leg press", Text.withoutTrailingParen("Leg press (77.5kg)"));
        assertEquals("Lateral raises (15kg each)", Text.loggedName("Lateral raises", "15", true));
        assertEquals("Plank", Text.loggedName("Plank", "", false));
        assertEquals("lat-pulldown", Text.slug("Lat pulldown"));
        assertEquals("row-seated-cable-vertical", Text.slug("Row (seated cable / vertical)"));
        assertTrue(Text.startsWith("Seated machine shoulder press").matcher("seated machine shoulder press (30kg)").find());
    }
}
