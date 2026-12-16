package io.github.slopeherqa.homeorganizer.task;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

	List<Task> findByHouseholdIdOrderByCreatedAtAsc(Long householdId);

	Optional<Task> findByIdAndHouseholdId(Long id, Long householdId);

}
