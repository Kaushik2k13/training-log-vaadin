package se.kaa.traininglog.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TrainingSessionRepository extends JpaRepository<TrainingSession, String> {

    List<TrainingSession> findAllByOrderByDateDescIdDesc();

    List<TrainingSession> findByDateBetweenOrderByDateAsc(LocalDate from, LocalDate to);

    List<TrainingSession> findByDate(LocalDate date);
}
