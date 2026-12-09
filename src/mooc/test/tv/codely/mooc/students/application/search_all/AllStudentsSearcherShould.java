package tv.codely.mooc.students.application.search_all;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tv.codely.mooc.students.application.StudentsResponse;
import tv.codely.mooc.students.domain.Student;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.mooc.students.domain.StudentRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

final class AllStudentsSearcherShould {
	private StudentRepository repository;
	private AllStudentsSearcher searcher;

	@BeforeEach
	void setUp() {
		repository = mock(StudentRepository.class);
		searcher = new AllStudentsSearcher(repository);
	}

	@Test
	void return_all_registered_students() {
		Student student = new Student(
			new StudentId("550e8400-e29b-41d4-a716-446655440000"),
			"Ana",
			"Perez",
			"ana@test.com"
		);
		when(repository.searchAll()).thenReturn(List.of(student));

		StudentsResponse response = searcher.search();

		assertEquals(1, response.students().size());
		assertEquals("Ana", response.students().get(0).name());
		assertEquals("ana@test.com", response.students().get(0).email());
		verify(repository).searchAll();
	}
}
