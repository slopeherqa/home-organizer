package io.github.slopeherqa.homeorganizer.task;

import jakarta.validation.constraints.NotNull;

/**
 * Data a client sends to mark a task as done or pending.
 */
public record TaskDoneRequest(@NotNull Boolean done) {
}
