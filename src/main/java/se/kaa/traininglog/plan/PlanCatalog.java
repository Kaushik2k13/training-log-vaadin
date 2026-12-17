package se.kaa.traininglog.plan;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The two-day plan and the swap list, read once from classpath:seed/plan.json and seed/alternatives.json.
 * To change targets, edit those files (or replace them with a newer export from the page) and restart.
 */
@Component
public class PlanCatalog {

    private final List<PlanDay> days;
    private final Map<String, List<Alternative>> alternatives;

    public PlanCatalog(ObjectMapper mapper) {
        this.days = List.copyOf(read(mapper, "seed/plan.json", new TypeReference<List<PlanDay>>() { }));
        this.alternatives = Map.copyOf(read(mapper, "seed/alternatives.json", new TypeReference<Map<String, List<Alternative>>>() { }));
    }

    private static <T> T read(ObjectMapper mapper, String path, TypeReference<T> type) {
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            return mapper.readValue(in, type);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + path, e);
        }
    }

    public List<PlanDay> days() {
        return days;
    }

    public PlanDay day(int index) {
        return days.get(index);
    }

    public List<Alternative> alternativesFor(PlanItem item) {
        return item.isCustom() ? List.of() : alternatives.getOrDefault(item.name(), List.of());
    }

    public Optional<Alternative> alternative(PlanItem item, String name) {
        return alternativesFor(item).stream().filter(a -> a.name().equals(name)).findFirst();
    }
}
