package se.kaa.traininglog.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "training_session")
public class TrainingSession {

    public enum Source { SEED, CHECKLIST, MANUAL }

    /** Same id scheme as the page: "log-2026-11-18", "chk-2026-12-09-day2", "e-…". */
    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 1000)
    private String notes = "";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Source source;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "session_exercise", joinColumns = @JoinColumn(name = "session_id"))
    @OrderColumn(name = "position")
    private List<ExerciseLine> exercises = new ArrayList<>();

    @Version
    private Long version;

    protected TrainingSession() {
    }

    public TrainingSession(String id, LocalDate date, String name, String notes, Source source, List<ExerciseLine> exercises) {
        this.id = id;
        this.date = date;
        this.name = name;
        this.notes = notes == null ? "" : notes;
        this.source = source;
        this.exercises = new ArrayList<>(exercises == null ? List.of() : exercises);
    }

    public boolean isBouldering() {
        return name != null && name.toLowerCase().contains("boulder");
    }

    public String getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getName() { return name; }
    public String getNotes() { return notes == null ? "" : notes; }
    public Source getSource() { return source; }
    public List<ExerciseLine> getExercises() { return exercises; }

    public void setNotes(String notes) { this.notes = notes == null ? "" : notes; }
    public void setName(String name) { this.name = name; }

    public void replaceExercises(List<ExerciseLine> lines) {
        exercises.clear();
        exercises.addAll(lines);
    }
}
