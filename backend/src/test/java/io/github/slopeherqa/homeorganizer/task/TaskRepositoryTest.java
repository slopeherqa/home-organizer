package io.github.slopeherqa.homeorganizer.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import io.github.slopeherqa.homeorganizer.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class TaskRepositoryTest {

	// Household created by the V1 migration
	private static final long DEFAULT_HOUSEHOLD_ID = 1L;

	@Autowired
	private TaskRepository taskRepository;

	@Autowired
	private TestEntityManager entityManager;

	@Test
	void savesTaskWithGeneratedIdAndDefaults() {
		Task task = new Task(DEFAULT_HOUSEHOLD_ID, "Take out the trash", "Recycling bin too",
				LocalDate.of(2026, 12, 20));

		Long id = taskRepository.saveAndFlush(task).getId();
		entityManager.clear();

		Task found = taskRepository.findById(id).orElseThrow();
		assertThat(found.getHouseholdId()).isEqualTo(DEFAULT_HOUSEHOLD_ID);
		assertThat(found.getTitle()).isEqualTo("Take out the trash");
		assertThat(found.getDescription()).isEqualTo("Recycling bin too");
		assertThat(found.getDueDate()).isEqualTo(LocalDate.of(2026, 12, 20));
		assertThat(found.isDone()).isFalse();
		assertThat(found.getCreatedAt()).isNotNull();
		assertThat(found.getUpdatedAt()).isNotNull();
	}

	@Test
	void findsOnlyTasksOfTheGivenHouseholdInCreationOrder() {
		long otherHouseholdId = createHousehold("Other home");
		taskRepository.saveAndFlush(new Task(DEFAULT_HOUSEHOLD_ID, "Water the plants", null, null));
		taskRepository.saveAndFlush(new Task(otherHouseholdId, "Clean the kitchen", null, null));
		taskRepository.saveAndFlush(new Task(DEFAULT_HOUSEHOLD_ID, "Do the laundry", null, null));

		List<Task> tasks = taskRepository.findByHouseholdIdOrderByCreatedAtAsc(DEFAULT_HOUSEHOLD_ID);

		assertThat(tasks).extracting(Task::getTitle).containsExactly("Water the plants", "Do the laundry");
	}

	@Test
	void rejectsTaskForNonExistentHousehold() {
		Task task = new Task(999L, "Orphan task", null, null);

		assertThatThrownBy(() -> taskRepository.saveAndFlush(task))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	private long createHousehold(String name) {
		Number id = (Number) entityManager.getEntityManager()
			.createNativeQuery("INSERT INTO household (name) VALUES (:name) RETURNING id")
			.setParameter("name", name)
			.getSingleResult();
		return id.longValue();
	}

}
