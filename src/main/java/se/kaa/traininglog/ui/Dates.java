package se.kaa.traininglog.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

final class Dates {

    static final Locale EN = Locale.US;
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("EEE, MMM d", EN);
    private static final DateTimeFormatter MONTH_DAY = DateTimeFormatter.ofPattern("MMM d", EN);

    private Dates() {
    }

    /** "Tue, Dec 9" */
    static String shortDate(LocalDate d) {
        return d.format(SHORT);
    }

    static String monthDay(LocalDate d) {
        return d.format(MONTH_DAY);
    }

    static String weekday(LocalDate d) {
        return d.getDayOfWeek().getDisplayName(TextStyle.FULL, EN);
    }

    static String monthShort(LocalDate d) {
        return d.getMonth().getDisplayName(TextStyle.SHORT, EN);
    }

    static String monthLong(int month) {
        return java.time.Month.of(month).getDisplayName(TextStyle.FULL, EN);
    }
}
