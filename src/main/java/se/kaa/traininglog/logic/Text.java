package se.kaa.traininglog.logic;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small text helpers shared by the plan, checklist and history. Framework-free so they are easy to test. */
public final class Text {

    private static final Pattern WEIGHT = Pattern.compile("\\(([\\d.]+)\\s*kg( each)?\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern WEIGHT_LOOSE = Pattern.compile("\\(([\\d.]+)\\s*kg", Pattern.CASE_INSENSITIVE);
    private static final Pattern TRAILING_PAREN = Pattern.compile("\\s*\\([^)]*\\)\\s*$");

    private Text() {
    }

    /** "Lat pulldown" → "lat-pulldown" (same keys as the page's checklist). */
    public static String slug(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    public static String orEmpty(String s) {
        return s == null ? "" : s;
    }

    /** Weight and "each" flag from a logged name like "Lateral raises (15kg each)". */
    public record Weight(String kg, boolean each) {
        public static final Weight NONE = new Weight("", false);
    }

    public static Weight weightIn(String name) {
        if (name == null) return Weight.NONE;
        Matcher m = WEIGHT.matcher(name);
        return m.find() ? new Weight(m.group(1), m.group(2) != null) : Weight.NONE;
    }

    /** Looser match used for the weight trail ("(23kg", "(12.5kg each)"). */
    public static String weightKg(String name) {
        if (name == null) return null;
        Matcher m = WEIGHT_LOOSE.matcher(name);
        return m.find() ? m.group(1) : null;
    }

    /** "Leg press (77.5kg)" → "Leg press". */
    public static String withoutTrailingParen(String s) {
        return TRAILING_PAREN.matcher(orEmpty(s)).replaceAll("");
    }

    /** Builds the logged name the same way the page does: "Base (Wkg each)". */
    public static String loggedName(String base, String kg, boolean each) {
        return isBlank(kg) ? base : base + " (" + kg + "kg" + (each ? " each" : "") + ")";
    }

    /** "^" + quoted name, case-insensitive: how swapped and custom exercises are found in history. */
    public static Pattern startsWith(String name) {
        return Pattern.compile("^" + Pattern.quote(name), Pattern.CASE_INSENSITIVE);
    }
}
