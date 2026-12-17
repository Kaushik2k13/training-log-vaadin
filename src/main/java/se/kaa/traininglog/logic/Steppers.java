package se.kaa.traininglog.logic;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The − / + buttons on the kg, sets and reps fields. Same rules as the page. */
public final class Steppers {

    private static final Pattern RANGE = Pattern.compile("^(\\d+)\\s*-\\s*(\\d+)$");
    private static final Pattern CLOCK = Pattern.compile("^(\\d+):(\\d\\d)(.*)$");
    private static final Pattern SECONDS = Pattern.compile("^(\\d+)(s)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern LEADING_INT = Pattern.compile("^(\\d+)(.*)$");

    private Steppers() {
    }

    /** ±2.5 kg, never below zero; zero shows as empty. Accepts "12,5". */
    public static String stepKg(String v, int dir) {
        double n;
        try {
            n = Double.parseDouble(Text.orEmpty(v).trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            n = 0;
        }
        n = Math.max(0, Math.round((n + dir * 2.5) * 10) / 10.0);
        if (n == 0) return "";
        return n == Math.rint(n) ? String.valueOf((long) n) : String.valueOf(n);
    }

    public static String stepInt(String v, int dir) {
        int n;
        try {
            n = Integer.parseInt(Text.orEmpty(v).trim());
        } catch (NumberFormatException e) {
            n = 0;
        }
        n = Math.max(0, n + dir);
        return n == 0 ? "" : String.valueOf(n);
    }

    /**
     * Reps can be "10", "8-10", "10/leg", "1:30", "25s" or "10 min".
     * A range snaps to one end, a clock moves 5 s, seconds move 5, anything with a leading number moves 1.
     */
    public static String stepReps(String v, int dir) {
        String s = Text.orEmpty(v).trim();
        if (s.isEmpty()) return dir > 0 ? "1" : "";
        Matcher m;
        if ((m = RANGE.matcher(s)).matches()) return dir > 0 ? m.group(2) : m.group(1);
        if ((m = CLOCK.matcher(s)).matches()) {
            int secs = Math.max(0, Integer.parseInt(m.group(1)) * 60 + Integer.parseInt(m.group(2)) + dir * 5);
            return (secs / 60) + ":" + String.format("%02d", secs % 60) + m.group(3);
        }
        if ((m = SECONDS.matcher(s)).matches()) return Math.max(0, Integer.parseInt(m.group(1)) + dir * 5) + m.group(2);
        if ((m = LEADING_INT.matcher(s)).matches()) return Math.max(0, Integer.parseInt(m.group(1)) + dir) + m.group(2);
        return s;
    }
}
