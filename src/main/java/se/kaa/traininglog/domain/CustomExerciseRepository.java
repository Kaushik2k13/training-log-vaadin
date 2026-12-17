package se.kaa.traininglog.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomExerciseRepository extends JpaRepository<CustomExercise, Long> {

    List<CustomExercise> findByDayIndexOrderByIdAsc(int dayIndex);
}
