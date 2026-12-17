package se.kaa.traininglog.logic;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeightTrendTest {

    private static WeightTrend.Point p(String d, double kg) {
        return new WeightTrend.Point(LocalDate.parse(d), kg);
    }

    @Test
    void singleWeighInHasNoChanges() {
        var s = WeightTrend.summarize(List.of(p("2026-12-09", 74.5))).orElseThrow();
        assertEquals(74.5, s.latest().kg());
        assertNull(s.sinceLast());
        assertNull(s.sinceFourWeeks());
        assertEquals("", WeightTrend.polyline(List.of(p("2026-12-09", 74.5)), 30, 520, 140, 12));
    }

    @Test
    void changesSinceLastAndAboutFourWeeks() {
        var s = WeightTrend.summarize(List.of(
                p("2026-12-09", 74.5), p("2026-12-02", 74.9), p("2026-11-11", 75.6), p("2026-11-25", 75.0))).orElseThrow();
        assertEquals(-0.4, s.sinceLast());
        assertEquals(-1.1, s.sinceFourWeeks());
        assertEquals(LocalDate.parse("2026-11-11"), s.fourWeeksRef());
        assertEquals(4, s.count());
        assertEquals(74.5, s.min());
        assertEquals(75.6, s.max());
    }

    @Test
    void formattingAndParsing() {
        assertEquals("+0.4 kg", WeightTrend.delta(0.4));
        assertEquals("−1.2 kg", WeightTrend.delta(-1.2));
        assertEquals("±0.0 kg", WeightTrend.delta(0));
        assertEquals(74.5, WeightTrend.parseKg("74,5").orElseThrow());
        assertTrue(WeightTrend.parseKg("7.45").isEmpty());
        assertTrue(WeightTrend.parseKg("abc").isEmpty());
    }

    @Test
    void polylineSpansTheBox() {
        String pts = WeightTrend.polyline(List.of(p("2026-12-01", 75.0), p("2026-12-09", 74.0)), 30, 520, 140, 12);
        assertEquals("12.0,12.0 508.0,128.0", pts);
    }
}
