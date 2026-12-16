package io.github.slopeherqa.homeorganizer.task;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

import io.github.slopeherqa.homeorganizer.TestcontainersConfiguration;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class TaskApiTest {

	private static final long MISSING_ID = 999_999L;

	@LocalServerPort
	private int port;

	@Autowired
	private TaskRepository taskRepository;

	@BeforeEach
	void setUp() {
		RestAssured.port = port;
		RestAssured.basePath = "/api/tasks";
		taskRepository.deleteAll();
	}

	@Test
	void createReturns201WithTaskAndLocation() {
		ExtractableResponse<Response> response = given()
			.contentType(ContentType.JSON)
			.body("""
					{"title": "Take out the trash", "description": "Recycling too", "dueDate": "2026-12-20"}
					""")
		.when()
			.post()
		.then()
			.statusCode(201)
			.body("id", notNullValue())
			.body("title", equalTo("Take out the trash"))
			.body("description", equalTo("Recycling too"))
			.body("dueDate", equalTo("2026-12-20"))
			.body("done", equalTo(false))
			.body("createdAt", notNullValue())
			.extract();

		long id = response.jsonPath().getLong("id");
		assertThat(response.header("Location")).endsWith("/api/tasks/" + id);
	}

	@Test
	void listReturnsTasksInCreationOrder() {
		createTask("Water the plants");
		createTask("Do the laundry");

		given()
		.when()
			.get()
		.then()
			.statusCode(200)
			.body("title", contains("Water the plants", "Do the laundry"));
	}

	@Test
	void listIsEmptyWhenThereAreNoTasks() {
		given()
		.when()
			.get()
		.then()
			.statusCode(200)
			.body("$", empty());
	}

	@Test
	void updateReplacesEditableFields() {
		long id = createTask("Old title");

		given()
			.contentType(ContentType.JSON)
			.body("""
					{"title": "New title", "dueDate": "2026-12-31"}
					""")
		.when()
			.put("/{id}", id)
		.then()
			.statusCode(200)
			.body("title", equalTo("New title"))
			.body("description", nullValue())
			.body("dueDate", equalTo("2026-12-31"));
	}

	@Test
	void patchDoneMarksTaskAsDoneAndBackToPending() {
		long id = createTask("Clean the kitchen");

		patchDone(id, true).statusCode(200).body("done", equalTo(true));
		patchDone(id, false).statusCode(200).body("done", equalTo(false));
	}

	@Test
	void deleteReturns204AndRemovesTask() {
		long id = createTask("Buy light bulbs");

		given()
		.when()
			.delete("/{id}", id)
		.then()
			.statusCode(204);

		given()
		.when()
			.get()
		.then()
			.body("$", empty());
	}

	@Test
	void createWithBlankTitleReturns400() {
		given()
			.contentType(ContentType.JSON)
			.body("""
					{"title": "   "}
					""")
		.when()
			.post()
		.then()
			.statusCode(400);
	}

	@Test
	void createWithTooLongTitleReturns400() {
		given()
			.contentType(ContentType.JSON)
			.body("{\"title\": \"" + "a".repeat(201) + "\"}")
		.when()
			.post()
		.then()
			.statusCode(400);
	}

	@Test
	void createWithMalformedJsonReturns400() {
		given()
			.contentType(ContentType.JSON)
			.body("{\"title\": ")
		.when()
			.post()
		.then()
			.statusCode(400);
	}

	@Test
	void patchDoneWithoutValueReturns400() {
		long id = createTask("Feed the cat");

		given()
			.contentType(ContentType.JSON)
			.body("{}")
		.when()
			.patch("/{id}/done", id)
		.then()
			.statusCode(400);
	}

	@Test
	void operationsOnMissingTaskReturn404() {
		given()
			.contentType(ContentType.JSON)
			.body("""
					{"title": "Any title"}
					""")
		.when()
			.put("/{id}", MISSING_ID)
		.then()
			.statusCode(404)
			.body("detail", equalTo("Task " + MISSING_ID + " not found"));

		patchDone(MISSING_ID, true).statusCode(404);

		given()
		.when()
			.delete("/{id}", MISSING_ID)
		.then()
			.statusCode(404);
	}

	private long createTask(String title) {
		return given()
			.contentType(ContentType.JSON)
			.body("{\"title\": \"" + title + "\"}")
		.when()
			.post()
		.then()
			.statusCode(201)
			.extract()
			.jsonPath()
			.getLong("id");
	}

	private ValidatableResponse patchDone(long id, boolean done) {
		return given()
			.contentType(ContentType.JSON)
			.body("{\"done\": " + done + "}")
		.when()
			.patch("/{id}/done", id)
		.then();
	}

}
