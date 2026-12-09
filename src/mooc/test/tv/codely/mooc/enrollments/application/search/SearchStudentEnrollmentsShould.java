package tv.codely.mooc.enrollments.application.search;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tv.codely.mooc.courses.domain.CourseIdMother;
import tv.codely.mooc.enrollments.domain.Enrollment;
import tv.codely.mooc.enrollments.domain.EnrollmentRepository;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.mooc.students.domain.StudentIdMother;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

final class SearchStudentEnrollmentsShould {

    private final StudentId studentId = StudentIdMother.random();

    private EnrollmentRepository     repository;
    private SearchStudentEnrollments searcher;

    @BeforeEach
    void setUp() {
        repository = mock(EnrollmentRepository.class);
        searcher   = new SearchStudentEnrollments(repository);
    }

    @Test
    void return_enrollments_of_the_student() {
        Enrollment enrollment = new Enrollment("e1", studentId, CourseIdMother.random());
        when(repository.searchByStudent(studentId)).thenReturn(List.of(enrollment));

        assertEquals(List.of(enrollment), searcher.search(studentId));
    }

    @Test
    void return_empty_list_when_student_has_no_enrollments() {
        when(repository.searchByStudent(studentId)).thenReturn(List.of());

        assertTrue(searcher.search(studentId).isEmpty());
    }
}
