package se.kaa.traininglog.logic;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** ISO weeks (Monday first), as on the page's week strip and month view. */
public final class Weeks {

    private Weeks() {
    }

    public static List<LocalDate> weekOf(LocalDate ref) {
        LocalDate monday = ref.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<LocalDate> days = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) days.add(monday.plusDays(i));
        return days;
    }

    public static int isoWeek(LocalDate d) {
        return d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
    }

    public static int count(List<LocalDate> days, Predicate<LocalDate> hit) {
        return (int) days.stream().filter(hit).count();
    }

    /**
     * Weeks in a row with at least {@code goal} gym days, counting back from this week.
     * The current week does not break the streak while it is still under the goal.
     */
    public static int streak(LocalDate today, Set<LocalDate> gymDays, int goal) {
        int streak = 0;
        for (int k = 0; k < 60; k++) {
            int c = count(weekOf(today.minusWeeks(k)), gymDays::contains);
            if (c >= goal) streak++;
            else if (k > 0) break;
        }
        return streak;
    }
}
