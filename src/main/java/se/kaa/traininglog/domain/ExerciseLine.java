package se.kaa.traininglog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** One logged exercise, e.g. name "Leg press (77.5kg)", sets "3", reps "10". Weight lives in the name, as in the original log. */
@Embeddable
public class ExerciseLine {

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 20)
    private String sets;

    @Column(length = 40)
    private String reps;

    protected ExerciseLine() {
    }

    public ExerciseLine(String name, String sets, String reps) {
        this.name = name;
        this.sets = sets == null ? "" : sets;
        this.reps = reps == null ? "" : reps;
    }

    public String getName() { return name; }
    public String getSets() { return sets == null ? "" : sets; }
    public String getReps() { return reps == null ? "" : reps; }

    /** "3 × 10", "10 min", "" … */
    public String setsByReps() {
        String s = getSets(), r = getReps();
        if (!s.isBlank() && !r.isBlank()) return s + " × " + r;
        return s.isBlank() ? r : s;
    }
}
