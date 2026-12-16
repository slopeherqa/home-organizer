package io.github.slopeherqa.homeorganizer.task;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data a client sends to create a task or to replace its editable fields.
 */
public record TaskRequest(
		@NotBlank @Size(max = 200) String title,
		@Size(max = 1000) String description,
		LocalDate dueDate) {
}
