package tv.codely.mooc.enrollments.infrastructure.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tv.codely.mooc.courses.domain.CourseIdMother;
import tv.codely.mooc.enrollments.domain.Enrollment;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.mooc.students.domain.StudentIdMother;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class InMemoryEnrollmentRepositoryShould {

    private final StudentId student      = StudentIdMother.random();
    private final StudentId otherStudent = StudentIdMother.random();

    private InMemoryEnrollmentRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryEnrollmentRepository();
    }

    @Test
    void return_all_enrollments_of_a_student() {
        repository.save(enrollmentOf("e1", student));
        repository.save(enrollmentOf("e2", student));

        assertEquals(2, repository.searchByStudent(student).size());
    }

    @Test
    void return_empty_list_when_student_has_no_enrollments() {
        assertTrue(repository.searchByStudent(StudentIdMother.random()).isEmpty());
    }

    @Test
    void return_only_enrollments_of_that_student() {
        repository.save(enrollmentOf("e1", student));
        repository.save(enrollmentOf("e2", otherStudent));

        List<Enrollment> result = repository.searchByStudent(student);

        assertEquals(1, result.size());
        assertEquals(student, result.get(0).studentId());
    }

    private Enrollment enrollmentOf(String enrollmentId, StudentId studentId) {
        return new Enrollment(enrollmentId, studentId, CourseIdMother.random());
    }
}
