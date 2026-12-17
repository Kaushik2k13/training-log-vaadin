package se.kaa.traininglog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** An exercise you added to a day yourself. It stays in that day's list until removed. */
@Entity
@Table(name = "custom_exercise")
public class CustomExercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "day_index", nullable = false)
    private int dayIndex;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 20)
    private String weight;

    @Column(length = 20)
    private String sets;

    @Column(length = 40)
    private String reps;

    protected CustomExercise() {
    }

    public CustomExercise(int dayIndex, String name, String weight, String sets, String reps) {
        this.dayIndex = dayIndex;
        this.name = name;
        this.weight = weight;
        this.sets = sets;
        this.reps = reps;
    }

    public Long getId() { return id; }
    public int getDayIndex() { return dayIndex; }
    public String getName() { return name; }
    public String getWeight() { return weight == null ? "" : weight; }
    public String getSets() { return sets == null ? "" : sets; }
    public String getReps() { return reps == null ? "" : reps; }
}
