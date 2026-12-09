package tv.codely.apps.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("api")
final class ProjectApiTest {

	private static final Duration MAX_RESPONSE_TIME = Duration.ofSeconds(3);
	private final HttpClient client = HttpClient.newBuilder().connectTimeout(MAX_RESPONSE_TIME).build();

	@Test
	void health_check_returns_200_within_expected_time() throws Exception {
		TimedResponse response = execute(
			HttpRequest.newBuilder(URI.create("http://localhost:8030/health-check")).GET().build()
		);

		assertEquals(200, response.response().statusCode());
		assertTrue(response.elapsed().compareTo(MAX_RESPONSE_TIME) < 0);
	}

	@Test
	void courses_api_returns_json_within_expected_time() throws Exception {
		TimedResponse response = execute(HttpRequest.newBuilder(URI.create("http://localhost:8040/courses")).GET().build());

		assertEquals(200, response.response().statusCode());
		assertTrue(response.elapsed().compareTo(MAX_RESPONSE_TIME) < 0);
		assertTrue(response.response().body().trim().startsWith("["));
	}

	@Test
	void students_api_validates_business_rule_for_duplicate_email() throws Exception {
		String email = "api-" + UUID.randomUUID() + "@test.com";
		String body = String.format("{\"name\":\"API\",\"surname\":\"Test\",\"email\":\"%s\"}", email);

		HttpRequest request = HttpRequest
			.newBuilder(URI.create("http://localhost:8030/students"))
			.header("Content-Type", "application/json")
			.POST(HttpRequest.BodyPublishers.ofString(body))
			.build();

		TimedResponse first = execute(request);
		TimedResponse duplicate = execute(request);

		assertEquals(201, first.response().statusCode());
		assertEquals("Student registered successfully", first.response().body());
		assertEquals(409, duplicate.response().statusCode());
		assertTrue(duplicate.response().body().toLowerCase().contains("already"));
		assertTrue(first.elapsed().compareTo(MAX_RESPONSE_TIME) < 0);
		assertTrue(duplicate.elapsed().compareTo(MAX_RESPONSE_TIME) < 0);
	}

	private TimedResponse execute(HttpRequest request) throws Exception {
		long start = System.nanoTime();
		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
		Duration elapsed = Duration.ofNanos(System.nanoTime() - start);
		return new TimedResponse(response, elapsed);
	}

	private record TimedResponse(HttpResponse<String> response, Duration elapsed) {}
}
