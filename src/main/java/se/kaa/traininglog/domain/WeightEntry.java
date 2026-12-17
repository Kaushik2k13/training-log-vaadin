package se.kaa.traininglog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** One weigh-in. At most one per day; logging the same day again replaces it. */
@Entity
@Table(name = "weight_entry")
public class WeightEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate date;

    @Column(nullable = false)
    private double kg;

    @Column(length = 200)
    private String note = "";

    protected WeightEntry() {
    }

    public WeightEntry(LocalDate date, double kg, String note) {
        this.date = date;
        this.kg = kg;
        this.note = note == null ? "" : note;
    }

    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public double getKg() { return kg; }
    public String getNote() { return note == null ? "" : note; }

    public void update(double kg, String note) {
        this.kg = kg;
        this.note = note == null ? "" : note;
    }
}
