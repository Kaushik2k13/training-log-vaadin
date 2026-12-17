package se.kaa.traininglog.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ChecklistEntryRepository extends JpaRepository<ChecklistEntry, Long> {

    List<ChecklistEntry> findByDayIndexAndDate(int dayIndex, LocalDate date);

    Optional<ChecklistEntry> findByDayIndexAndDateAndItemKey(int dayIndex, LocalDate date, String itemKey);

    @Modifying
    @Query("delete from ChecklistEntry c where c.dayIndex = :day and c.date = :date")
    void clearDay(int day, LocalDate date);

    @Modifying
    @Query("delete from ChecklistEntry c where c.date < :before")
    int deleteOlderThan(LocalDate before);
}
