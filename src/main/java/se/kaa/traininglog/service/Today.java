package se.kaa.traininglog.service;

import org.springframework.stereotype.Component;
import se.kaa.traininglog.TrainingLogProperties;

import java.time.Clock;
import java.time.LocalDate;

/** "Today" in the configured time zone, so ticks reset at local midnight. Swap the clock in tests. */
@Component
public class Today {

    private Clock clock;

    public Today(TrainingLogProperties props) {
        this.clock = Clock.system(props.zoneId());
    }

    public LocalDate get() {
        return LocalDate.now(clock);
    }

    void useClock(Clock clock) {
        this.clock = clock;
    }
}
