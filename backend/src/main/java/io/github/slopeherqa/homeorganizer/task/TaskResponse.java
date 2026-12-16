package io.github.slopeherqa.homeorganizer.task;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Task data the API returns to clients.
 */
public record TaskResponse(
		Long id,
		String title,
		String description,
		boolean done,
		LocalDate dueDate,
		Instant createdAt,
		Instant updatedAt) {

	static TaskResponse from(Task task) {
		return new TaskResponse(task.getId(), task.getTitle(), task.getDescription(), task.isDone(),
				task.getDueDate(), task.getCreatedAt(), task.getUpdatedAt());
	}

}
