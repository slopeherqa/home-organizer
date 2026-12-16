package io.github.slopeherqa.homeorganizer.task;

import java.util.List;

import io.github.slopeherqa.homeorganizer.household.CurrentHousehold;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

	private final TaskRepository taskRepository;

	private final CurrentHousehold currentHousehold;

	public TaskService(TaskRepository taskRepository, CurrentHousehold currentHousehold) {
		this.taskRepository = taskRepository;
		this.currentHousehold = currentHousehold;
	}

	@Transactional(readOnly = true)
	public List<TaskResponse> findAll() {
		return taskRepository.findByHouseholdIdOrderByCreatedAtAsc(currentHousehold.getId())
			.stream()
			.map(TaskResponse::from)
			.toList();
	}

	@Transactional
	public TaskResponse create(TaskRequest request) {
		Task task = new Task(currentHousehold.getId(), request.title(), request.description(), request.dueDate());
		return TaskResponse.from(taskRepository.save(task));
	}

	@Transactional
	public TaskResponse update(Long id, TaskRequest request) {
		Task task = findOwnTask(id);
		task.update(request.title(), request.description(), request.dueDate());
		return TaskResponse.from(taskRepository.saveAndFlush(task));
	}

	@Transactional
	public TaskResponse updateDone(Long id, boolean done) {
		Task task = findOwnTask(id);
		if (done) {
			task.markAsDone();
		}
		else {
			task.markAsPending();
		}
		return TaskResponse.from(taskRepository.saveAndFlush(task));
	}

	@Transactional
	public void delete(Long id) {
		taskRepository.delete(findOwnTask(id));
	}

	private Task findOwnTask(Long id) {
		return taskRepository.findByIdAndHouseholdId(id, currentHousehold.getId())
			.orElseThrow(() -> new TaskNotFoundException(id));
	}

}
