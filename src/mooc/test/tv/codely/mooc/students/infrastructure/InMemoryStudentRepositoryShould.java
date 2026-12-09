package tv.codely.mooc.students.infrastructure;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tv.codely.mooc.students.domain.Student;
import tv.codely.mooc.students.domain.StudentId;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class InMemoryStudentRepositoryShould {
	private InMemoryStudentRepository repository;

	@BeforeEach
	void setUp() {
		repository = new InMemoryStudentRepository();
	}

	@Test
	void find_student_by_id_for_enrollment_lookup() {
		String id = "550e8400-e29b-41d4-a716-446655440000";
		repository.save(new Student(new StudentId(id), "Ana", "Perez", "ana@test.com"));

		assertTrue(repository.exists(id));
		assertFalse(repository.exists("4c6f8a20-7f36-4c2e-b5ae-55eb3a56f123"));
	}
}
