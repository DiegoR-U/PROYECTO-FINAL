package tv.codely.apps.functional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

@Tag("functional")
final class CourseFunctionalTest {

	private static final String COURSES_URL = "http://localhost:8041/courses";

	private WebDriver driver;
	private WebDriverWait wait;

	@BeforeEach
	void setup() {
		FirefoxOptions options = new FirefoxOptions();
		options.addArguments("-headless");
		options.setBinary("/snap/firefox/current/usr/lib/firefox/firefox");
		driver = new FirefoxDriver(options);
		wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	}

	@AfterEach
	void teardown() {
		if (driver != null) {
			driver.quit();
		}
	}

	@Test
	void create_and_find_a_course() {
		String id = UUID.randomUUID().toString();
		String name = "Curso Selenium " + id.substring(0, 8);
		String duration = "5 days";

		createCourse(id, name, duration);
		filterBy("id", "=", id);

		WebElement row = wait.until(d ->
			d
				.findElements(By.cssSelector("#courses-list tr"))
				.stream()
				.filter(candidate -> candidate.getText().contains(id))
				.findFirst()
				.orElse(null)
		);

		List<WebElement> cells = row.findElements(By.tagName("td"));
		assertEquals(id, cells.get(0).getText());
		assertEquals(name, cells.get(1).getText());
		assertEquals(duration, cells.get(2).getText());
	}

	@Test
	void reject_a_course_with_empty_name() {
		driver.get(COURSES_URL);

		driver.findElement(By.name("id")).clear();
		driver.findElement(By.name("id")).sendKeys(UUID.randomUUID().toString());
		driver.findElement(By.name("duration")).sendKeys("5 days");
		driver.findElement(By.cssSelector("button[type='submit']")).click();

		wait.until(d -> !d.findElements(By.cssSelector(".text-red-500")).isEmpty());
		assertFalse(driver.findElements(By.cssSelector(".text-red-500")).isEmpty());
	}

	@Test
	void filter_an_existing_course_by_name() {
		String id = UUID.randomUUID().toString();
		String name = "Java Functional " + id.substring(0, 8);

		createCourse(id, name, "3 days");
		filterBy("name", "CONTAINS", name);

		boolean found = wait.until(d ->
			d.findElements(By.cssSelector("#courses-list tr")).stream().anyMatch(row -> row.getText().contains(name))
		);

		assertTrue(found);
	}

	private void createCourse(String id, String name, String duration) {
		driver.get(COURSES_URL);
		driver.findElement(By.name("id")).clear();
		driver.findElement(By.name("id")).sendKeys(id);
		driver.findElement(By.name("name")).sendKeys(name);
		driver.findElement(By.name("duration")).sendKeys(duration);
		driver.findElement(By.cssSelector("button[type='submit']")).click();
		wait.until(d -> d.getCurrentUrl().endsWith("/courses"));
	}

	private void filterBy(String fieldValue, String operatorValue, String value) {
		driver.findElement(By.id("add-field-button")).click();
		new Select(driver.findElement(By.name("filters[0][field]"))).selectByValue(fieldValue);
		new Select(driver.findElement(By.name("filters[0][operator]"))).selectByValue(operatorValue);
		driver.findElement(By.name("filters[0][value]")).sendKeys(value);
		driver.findElement(By.id("filter-button")).click();
	}
}
