package io.github.slopeherqa.homeorganizer.task;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "task")
public class Task {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "household_id", nullable = false)
	private Long householdId;

	@Column(nullable = false)
	private String title;

	private String description;

	@Column(nullable = false)
	private boolean done;

	@Column(name = "due_date")
	private LocalDate dueDate;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Task() {
		// Required by JPA
	}

	public Task(Long householdId, String title, String description, LocalDate dueDate) {
		this.householdId = householdId;
		this.title = title;
		this.description = description;
		this.dueDate = dueDate;
		this.done = false;
	}

	public void update(String title, String description, LocalDate dueDate) {
		this.title = title;
		this.description = description;
		this.dueDate = dueDate;
	}

	public void markAsDone() {
		this.done = true;
	}

	public void markAsPending() {
		this.done = false;
	}

	public Long getId() {
		return id;
	}

	public Long getHouseholdId() {
		return householdId;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public boolean isDone() {
		return done;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

}
