package tv.codely.apps.functional;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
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
final class StudentEnrollmentFunctionalTest {

	private static final String FRONTEND = "http://localhost:8041";

	private WebDriver driver;
	private WebDriverWait wait;

	@BeforeEach
	void setUp() {
		FirefoxOptions options = new FirefoxOptions();
		options.addArguments("-headless");
		options.setBinary("/snap/firefox/current/usr/lib/firefox/firefox");
		driver = new FirefoxDriver(options);
		wait = new WebDriverWait(driver, Duration.ofSeconds(30));
	}

	@AfterEach
	void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}

	@Test
	void register_student_and_enroll_in_an_existing_course() {
		String suffix = UUID.randomUUID().toString().substring(0, 8);
		String courseName = "Enrollment Functional " + suffix;
		String studentEmail = "student-" + suffix + "@test.com";

		createCourse(courseName);
		registerStudent(studentEmail);
		enrollStudent(studentEmail, courseName);

		assertTrue(driver.findElement(By.id("enrollment-success")).getText().contains("correctamente"));
	}

	private void createCourse(String courseName) {
		driver.get(FRONTEND + "/courses");
		driver.findElement(By.name("id")).clear();
		driver.findElement(By.name("id")).sendKeys(UUID.randomUUID().toString());
		driver.findElement(By.name("name")).sendKeys(courseName);
		driver.findElement(By.name("duration")).sendKeys("4 days");
		driver.findElement(By.cssSelector("button[type='submit']")).click();
	}

	private void registerStudent(String email) {
		driver.get(FRONTEND + "/students");
		driver.findElement(By.id("name")).sendKeys("Ana");
		driver.findElement(By.id("surname")).sendKeys("Perez");
		driver.findElement(By.id("email")).sendKeys(email);
		driver.findElement(By.id("register-student-button")).click();

		wait.until(d -> !d.findElements(By.id("student-success")).isEmpty());
		assertTrue(driver.getPageSource().contains(email));
	}

	private void enrollStudent(String email, String courseName) {
		driver.get(FRONTEND + "/enrollments");

		WebElement studentOption = wait.until(d ->
			d
				.findElements(By.cssSelector("#studentId option"))
				.stream()
				.filter(option -> option.getText().contains(email))
				.findFirst()
				.orElse(null)
		);
		new Select(driver.findElement(By.id("studentId"))).selectByValue(studentOption.getAttribute("value"));

		WebElement courseOption = wait.until(d ->
			d
				.findElements(By.cssSelector("#courseId option"))
				.stream()
				.filter(option -> option.getText().contains(courseName))
				.findFirst()
				.orElse(null)
		);
		new Select(driver.findElement(By.id("courseId"))).selectByValue(courseOption.getAttribute("value"));

		driver.findElement(By.id("enroll-button")).click();
		wait.until(d -> !d.findElements(By.id("enrollment-success")).isEmpty());
	}
}
