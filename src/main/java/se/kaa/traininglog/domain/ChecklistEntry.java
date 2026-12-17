package se.kaa.traininglog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

/**
 * Today's tick and edits for one plan item. Rows are keyed by date, so ticks "reset" on a new day
 * simply because the view only reads today's rows. A null weight/sets/reps means "use the plan default".
 */
@Entity
@Table(name = "checklist_entry",
        uniqueConstraints = @UniqueConstraint(columnNames = {"day_index", "date", "item_key"}))
public class ChecklistEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "day_index", nullable = false)
    private int dayIndex;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "item_key", nullable = false, length = 120)
    private String itemKey;

    private boolean done;

    @Column(length = 20)
    private String weight;

    @Column(length = 20)
    private String sets;

    @Column(length = 40)
    private String reps;

    /** Name of the alternative picked for today, or null for the planned exercise. */
    @Column(length = 120)
    private String alt;

    protected ChecklistEntry() {
    }

    public ChecklistEntry(int dayIndex, LocalDate date, String itemKey) {
        this.dayIndex = dayIndex;
        this.date = date;
        this.itemKey = itemKey;
    }

    public int getDayIndex() { return dayIndex; }
    public LocalDate getDate() { return date; }
    public String getItemKey() { return itemKey; }
    public boolean isDone() { return done; }
    public String getWeight() { return weight; }
    public String getSets() { return sets; }
    public String getReps() { return reps; }
    public String getAlt() { return alt; }

    public void setDone(boolean done) { this.done = done; }
    public void setWeight(String weight) { this.weight = weight; }
    public void setSets(String sets) { this.sets = sets; }
    public void setReps(String reps) { this.reps = reps; }

    /** Swapping resets today's numbers so the alternative's own defaults show. */
    public void swapTo(String alt) {
        this.alt = (alt == null || alt.isBlank()) ? null : alt;
        this.weight = null;
        this.sets = null;
        this.reps = null;
    }
}
