package dev.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas funcionales (Selenium) del módulo de inscripciones: página /enrollments.html.
 */
public class EnrollmentsSeleniumTest {

	private WebDriver driver;
	private WebDriverWait wait;

	@BeforeEach
	void abrirPagina() {
		driver = DriverFactory.create();
		wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		driver.get(DriverFactory.baseUrl() + "/enrollments.html");
	}

	@AfterEach
	void cerrarNavegador() {
		if (driver != null) driver.quit();
	}

	private String uuid() {
		return UUID.randomUUID().toString();
	}

	// Crea un curso por la API para tener un curso existente en la prueba
	private String crearCurso() throws Exception {
		String courseId = uuid();
		HttpRequest request = HttpRequest.newBuilder()
			.uri(URI.create(DriverFactory.baseUrl() + "/courses/" + courseId))
			.header("Content-Type", "application/json")
			.PUT(HttpRequest.BodyPublishers.ofString("{\"name\":\"Curso Selenium\",\"duration\":\"5 hours\"}"))
			.build();
		HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
		assertEquals(201, response.statusCode(), "No se pudo crear el curso de prueba");
		return courseId;
	}

	private void inscribir(String studentId, String courseId) {
		driver.findElement(By.id("studentId")).sendKeys(studentId);
		driver.findElement(By.id("courseId")).sendKeys(courseId);
		driver.findElement(By.id("enroll-button")).click();
	}

	private void consultar(String studentId) {
		driver.findElement(By.id("searchStudentId")).sendKeys(studentId);
		driver.findElement(By.id("search-button")).click();
	}

	// Espera a que el script de la página escriba el código HTTP en el elemento indicado
	private String esperarCodigoHttp(String elementId) {
		return wait.until(d -> {
			String status = d.findElement(By.id(elementId)).getDomAttribute("data-status");
			return (status == null || status.isEmpty()) ? null : status;
		});
	}

	@Test
	void IN01_rechazaCursoInexistente() {
		String courseId = uuid();
		inscribir(uuid(), courseId);

		assertEquals("404", esperarCodigoHttp("message"));
		assertTrue(driver.findElement(By.id("message")).getText().contains(courseId));
	}

	@Test
	void IN02_rechazaEstudianteInexistente() throws Exception {
		String studentId = uuid();
		inscribir(studentId, crearCurso());

		assertEquals("404", esperarCodigoHttp("message"));
		assertTrue(driver.findElement(By.id("message")).getText().contains(studentId));
	}

	@Test
	void IN03_rechazaIdsInvalidos() {
		inscribir("no-es-un-uuid", uuid());

		assertEquals("400", esperarCodigoHttp("message"));
		assertEquals("Invalid studentId or courseId", driver.findElement(By.id("message")).getText());
	}

	@Test
	void IN04_rechazaCamposVacios() {
		driver.findElement(By.id("enroll-button")).click();

		assertEquals("400", esperarCodigoHttp("message"));
	}

	@Test
	void IN05_consultaEstudianteSinInscripciones() {
		consultar(uuid());

		assertEquals("200", esperarCodigoHttp("search-message"));
		assertEquals("0", driver.findElement(By.id("search-message")).getDomAttribute("data-count"));
		assertEquals("El estudiante no tiene inscripciones", driver.findElement(By.id("search-message")).getText());
	}

	@Test
	void IN06_consultaConIdInvalido() {
		consultar("no-es-un-uuid");

		assertEquals("400", esperarCodigoHttp("search-message"));
		assertEquals("ID de estudiante inválido", driver.findElement(By.id("search-message")).getText());
	}
}
