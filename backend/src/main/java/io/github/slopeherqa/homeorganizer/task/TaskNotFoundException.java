package io.github.slopeherqa.homeorganizer.task;

public class TaskNotFoundException extends RuntimeException {

	public TaskNotFoundException(Long id) {
		super("Task " + id + " not found");
	}

}
