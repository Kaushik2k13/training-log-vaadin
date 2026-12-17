package se.kaa.traininglog.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns a pasted list ("Leg press 3x12", "- Plank 1 set", "2. Calf raises 20 reps") into rows. */
public final class ExerciseLineParser {

    public record Parsed(String name, String sets, String reps) {
    }

    private static final Pattern BULLET = Pattern.compile("^[\\s•\\-*]+|^\\d+[.)]\\s*");
    private static final Pattern SETS_X_REPS = Pattern.compile(
            "^(.*?)[\\s:,–—-]*\\b(\\d+(?:-\\d+)?)\\s*[x×]\\s*(\\d+(?:[-–]\\d+)?)\\s*(?:reps?)?\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern ONLY_SETS = Pattern.compile("^(.*?)[\\s:,–—-]+(\\d+(?:-\\d+)?)\\s*sets?\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern ONLY_REPS = Pattern.compile("^(.*?)[\\s:,–—-]+(\\d+(?:[-–]\\d+)?)\\s*reps?\\s*$", Pattern.CASE_INSENSITIVE);

    private ExerciseLineParser() {
    }

    public static Optional<Parsed> parseLine(String raw) {
        String line = Text.orEmpty(raw).trim();
        if (line.isEmpty()) return Optional.empty();
        line = BULLET.matcher(line).replaceFirst("").trim();
        if (line.isEmpty()) return Optional.empty();
        Matcher m;
        if ((m = SETS_X_REPS.matcher(line)).matches()) {
            String name = m.group(1).trim().replaceAll("[-–—:,]+$", "").trim();
            return Optional.of(new Parsed(name, m.group(2), m.group(3)));
        }
        if ((m = ONLY_SETS.matcher(line)).matches()) return Optional.of(new Parsed(m.group(1).trim(), m.group(2), ""));
        if ((m = ONLY_REPS.matcher(line)).matches()) return Optional.of(new Parsed(m.group(1).trim(), "", m.group(2)));
        return Optional.of(new Parsed(line, "", ""));
    }

    public static List<Parsed> parseAll(String text) {
        List<Parsed> out = new ArrayList<>();
        for (String line : Text.orEmpty(text).split("\\R")) parseLine(line).ifPresent(out::add);
        return out;
    }
}
