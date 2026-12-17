package se.kaa.traininglog.logic;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Latest weight, change since the last weigh-in and over about four weeks, and points for a small chart. */
public final class WeightTrend {

    public record Point(LocalDate date, double kg) {
    }

    public record Summary(Point latest, Double sinceLast, Double sinceFourWeeks, LocalDate fourWeeksRef, int count,
                          double min, double max) {
    }

    private WeightTrend() {
    }

    public static Optional<Summary> summarize(List<Point> points) {
        if (points.isEmpty()) return Optional.empty();
        List<Point> asc = new ArrayList<>(points);
        asc.sort(Comparator.comparing(Point::date));
        Point latest = asc.getLast();
        Double sinceLast = asc.size() > 1 ? round1(latest.kg() - asc.get(asc.size() - 2).kg()) : null;

        // The weigh-in closest to 28 days before the latest, if one is at least 14 days older.
        Point ref = null;
        LocalDate target = latest.date().minusDays(28);
        for (Point p : asc) {
            if (ChronoUnit.DAYS.between(p.date(), latest.date()) < 14) continue;
            if (ref == null || Math.abs(ChronoUnit.DAYS.between(p.date(), target))
                    < Math.abs(ChronoUnit.DAYS.between(ref.date(), target))) ref = p;
        }
        Double sinceFour = ref == null ? null : round1(latest.kg() - ref.kg());
        double min = asc.stream().mapToDouble(Point::kg).min().orElse(0);
        double max = asc.stream().mapToDouble(Point::kg).max().orElse(0);
        return Optional.of(new Summary(latest, sinceLast, sinceFour, ref == null ? null : ref.date(), asc.size(), min, max));
    }

    public static double round1(double v) {
        return Math.round(v * 10) / 10.0;
    }

    /** "74.5" */
    public static String kg(double v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }

    /** "+0.4 kg", "−1.2 kg", "±0.0 kg" */
    public static String delta(double d) {
        if (d > 0) return "+" + kg(d) + " kg";
        if (d < 0) return "−" + kg(-d) + " kg";
        return "±0.0 kg";
    }

    /** Parses "74,5" or "74.5"; empty if not a number in a sensible range. */
    public static Optional<Double> parseKg(String raw) {
        try {
            double v = Double.parseDouble(Text.orEmpty(raw).trim().replace(',', '.'));
            return v >= 30 && v <= 250 ? Optional.of(round1(v)) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    /**
     * An SVG polyline for the last {@code maxPoints} weigh-ins, x spaced by date, y scaled to the range with padding.
     * Returns the "points" attribute value, or empty with fewer than two weigh-ins.
     */
    public static String polyline(List<Point> points, int maxPoints, double width, double height, double pad) {
        List<Point> asc = new ArrayList<>(points);
        asc.sort(Comparator.comparing(Point::date));
        if (asc.size() > maxPoints) asc = asc.subList(asc.size() - maxPoints, asc.size());
        if (asc.size() < 2) return "";
        long span = Math.max(1, ChronoUnit.DAYS.between(asc.getFirst().date(), asc.getLast().date()));
        double lo = asc.stream().mapToDouble(Point::kg).min().orElse(0);
        double hi = asc.stream().mapToDouble(Point::kg).max().orElse(0);
        if (hi - lo < 1) { double mid = (hi + lo) / 2; lo = mid - 0.5; hi = mid + 0.5; }
        StringBuilder sb = new StringBuilder();
        for (Point p : asc) {
            double x = pad + (width - 2 * pad) * ChronoUnit.DAYS.between(asc.getFirst().date(), p.date()) / span;
            double y = pad + (height - 2 * pad) * (hi - p.kg()) / (hi - lo);
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(String.format(Locale.ROOT, "%.1f,%.1f", x, y));
        }
        return sb.toString();
    }
}
