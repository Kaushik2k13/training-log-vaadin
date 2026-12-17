package se.kaa.traininglog.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import se.kaa.traininglog.domain.ChecklistEntryRepository;
import se.kaa.traininglog.domain.ExerciseLine;
import se.kaa.traininglog.domain.TrainingSession;
import se.kaa.traininglog.domain.TrainingSessionRepository;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;

/**
 * Copies the page's logged sessions (seed/seed-sessions.json) into the database on start-up.
 * Only ids that are not there yet are added, so replacing the file with a newer export just adds the new ones.
 * Weigh-ins from seed/seed-weights.json are added only while there are none yet.
 * The original page and its data are never touched.
 */
@Component
public class SeedImporter implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedImporter.class);

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SeedExercise(String name, String sets, String reps) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SeedSession(String id, String date, String name, String notes, List<SeedExercise> exercises) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SeedWeight(String date, double kg, String note) {
    }

    private final ObjectMapper mapper;
    private final TrainingSessionRepository sessions;
    private final ChecklistEntryRepository checklist;
    private final Today today;
    private final WeightService weights;

    public SeedImporter(ObjectMapper mapper, TrainingSessionRepository sessions, ChecklistEntryRepository checklist,
                        Today today, WeightService weights) {
        this.mapper = mapper;
        this.weights = weights;
        this.sessions = sessions;
        this.checklist = checklist;
        this.today = today;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        List<SeedSession> seed;
        try (InputStream in = new ClassPathResource("seed/seed-sessions.json").getInputStream()) {
            seed = mapper.readValue(in, new TypeReference<>() { });
        }
        int added = 0;
        for (SeedSession s : seed) {
            if (s.id() == null || sessions.existsById(s.id())) continue;
            List<ExerciseLine> lines = s.exercises() == null ? List.of()
                    : s.exercises().stream().map(x -> new ExerciseLine(x.name(), x.sets(), x.reps())).toList();
            sessions.save(new TrainingSession(s.id(), LocalDate.parse(s.date()), s.name(), s.notes(),
                    TrainingSession.Source.SEED, lines));
            added++;
        }
        // Weigh-ins are seeded only into an empty table, so your own entries are never overwritten.
        if (weights.isEmpty()) {
            List<SeedWeight> seedWeights;
            try (InputStream in = new ClassPathResource("seed/seed-weights.json").getInputStream()) {
                seedWeights = mapper.readValue(in, new TypeReference<>() { });
            }
            seedWeights.forEach(w -> weights.log(LocalDate.parse(w.date()), w.kg(), w.note()));
            log.info("Seed import: {} weigh-ins", seedWeights.size());
        }
        int pruned = checklist.deleteOlderThan(today.get().minusDays(30));
        log.info("Seed import: {} new of {} sessions; pruned {} old checklist rows", added, seed.size(), pruned);
    }
}
