package tv.codely.mooc.enrollments.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tv.codely.mooc.courses.domain.CourseId;
import tv.codely.mooc.courses.domain.CourseIdMother;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.mooc.students.domain.StudentIdMother;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class EnrollmentPolicyShould {

    private final StudentId studentId = StudentIdMother.random();

    private EnrollmentPolicy policy;

    @BeforeEach
    void setUp() {
        policy = new EnrollmentPolicy();
    }

    @Test
    void allow_first_enrollment() {
        assertDoesNotThrow(
            () -> policy.ensureNotEnrolled(List.of(), studentId, CourseIdMother.random())
        );
    }

    @Test
    void reject_duplicate_enrollment() {
        CourseId courseId = CourseIdMother.random();
        List<Enrollment> existing = List.of(new Enrollment("e1", studentId, courseId));

        assertThrows(
            AlreadyEnrolled.class,
            () -> policy.ensureNotEnrolled(existing, studentId, courseId)
        );
    }

    @Test
    void allow_same_student_in_another_course() {
        List<Enrollment> existing = List.of(new Enrollment("e1", studentId, CourseIdMother.random()));

        assertDoesNotThrow(
            () -> policy.ensureNotEnrolled(existing, studentId, CourseIdMother.random())
        );
    }
}
