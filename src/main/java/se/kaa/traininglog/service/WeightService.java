package se.kaa.traininglog.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.kaa.traininglog.domain.WeightEntry;
import se.kaa.traininglog.domain.WeightEntryRepository;
import se.kaa.traininglog.logic.WeightTrend;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class WeightService {

    private final WeightEntryRepository weights;

    public WeightService(WeightEntryRepository weights) {
        this.weights = weights;
    }

    /** Newest first. */
    public List<WeightEntry> all() {
        return weights.findAllByOrderByDateDesc();
    }

    public List<WeightTrend.Point> points() {
        return all().stream().map(w -> new WeightTrend.Point(w.getDate(), w.getKg())).toList();
    }

    public Optional<WeightTrend.Summary> summary() {
        return WeightTrend.summarize(points());
    }

    public Optional<WeightEntry> on(LocalDate date) {
        return weights.findByDate(date);
    }

    /** Logs a weigh-in; a second one on the same day replaces the first. */
    @Transactional
    public WeightEntry log(LocalDate date, double kg, String note) {
        if (kg < 30 || kg > 250) throw new IllegalArgumentException("Weight must be between 30 and 250 kg");
        double v = WeightTrend.round1(kg);
        WeightEntry e = weights.findByDate(date).orElse(null);
        if (e == null) e = new WeightEntry(date, v, note);
        else e.update(v, note);
        return weights.save(e);
    }

    @Transactional
    public void delete(WeightEntry e) {
        weights.deleteById(e.getId());
    }

    public boolean isEmpty() {
        return weights.count() == 0;
    }
}
