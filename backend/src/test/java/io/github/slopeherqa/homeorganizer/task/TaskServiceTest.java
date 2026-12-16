package io.github.slopeherqa.homeorganizer.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import io.github.slopeherqa.homeorganizer.household.CurrentHousehold;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

	private static final long HOUSEHOLD_ID = 7L;

	@Mock
	private TaskRepository taskRepository;

	@Mock
	private CurrentHousehold currentHousehold;

	@InjectMocks
	private TaskService taskService;

	@BeforeEach
	void setUp() {
		when(currentHousehold.getId()).thenReturn(HOUSEHOLD_ID);
	}

	@Test
	void findAllReturnsTasksOfCurrentHousehold() {
		when(taskRepository.findByHouseholdIdOrderByCreatedAtAsc(HOUSEHOLD_ID))
			.thenReturn(List.of(new Task(HOUSEHOLD_ID, "Water the plants", null, null)));

		List<TaskResponse> tasks = taskService.findAll();

		assertThat(tasks).extracting(TaskResponse::title).containsExactly("Water the plants");
	}

	@Test
	void createSavesPendingTaskInCurrentHousehold() {
		when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));
		TaskRequest request = new TaskRequest("Take out the trash", "Recycling too", LocalDate.of(2026, 12, 20));

		TaskResponse response = taskService.create(request);

		ArgumentCaptor<Task> saved = ArgumentCaptor.forClass(Task.class);
		verify(taskRepository).save(saved.capture());
		assertThat(saved.getValue().getHouseholdId()).isEqualTo(HOUSEHOLD_ID);
		assertThat(response.title()).isEqualTo("Take out the trash");
		assertThat(response.description()).isEqualTo("Recycling too");
		assertThat(response.dueDate()).isEqualTo(LocalDate.of(2026, 12, 20));
		assertThat(response.done()).isFalse();
	}

	@Test
	void updateChangesEditableFields() {
		givenExistingTask(new Task(HOUSEHOLD_ID, "Old title", "Old description", null));

		TaskResponse response = taskService.update(1L,
				new TaskRequest("New title", null, LocalDate.of(2026, 12, 31)));

		assertThat(response.title()).isEqualTo("New title");
		assertThat(response.description()).isNull();
		assertThat(response.dueDate()).isEqualTo(LocalDate.of(2026, 12, 31));
	}

	@Test
	void updateDoneMarksTaskAsDoneAndBackToPending() {
		givenExistingTask(new Task(HOUSEHOLD_ID, "Do the laundry", null, null));

		assertThat(taskService.updateDone(1L, true).done()).isTrue();
		assertThat(taskService.updateDone(1L, false).done()).isFalse();
	}

	@Test
	void deleteRemovesTask() {
		Task task = new Task(HOUSEHOLD_ID, "Clean the kitchen", null, null);
		when(taskRepository.findByIdAndHouseholdId(1L, HOUSEHOLD_ID)).thenReturn(Optional.of(task));

		taskService.delete(1L);

		verify(taskRepository).delete(task);
	}

	@Test
	void operationsOnMissingTaskThrowNotFound() {
		when(taskRepository.findByIdAndHouseholdId(99L, HOUSEHOLD_ID)).thenReturn(Optional.empty());
		TaskRequest request = new TaskRequest("Any title", null, null);

		assertThatThrownBy(() -> taskService.update(99L, request)).isInstanceOf(TaskNotFoundException.class);
		assertThatThrownBy(() -> taskService.updateDone(99L, true)).isInstanceOf(TaskNotFoundException.class);
		assertThatThrownBy(() -> taskService.delete(99L)).isInstanceOf(TaskNotFoundException.class);
		verify(taskRepository, never()).delete(any(Task.class));
		verify(taskRepository, never()).saveAndFlush(any(Task.class));
	}

	private void givenExistingTask(Task task) {
		when(taskRepository.findByIdAndHouseholdId(1L, HOUSEHOLD_ID)).thenReturn(Optional.of(task));
		when(taskRepository.saveAndFlush(task)).thenReturn(task);
	}

}
