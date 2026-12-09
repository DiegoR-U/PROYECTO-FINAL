package tv.codely.mooc.enrollments.application.enroll;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tv.codely.mooc.courses.domain.CourseId;
import tv.codely.mooc.courses.domain.CourseIdMother;
import tv.codely.mooc.courses.domain.CourseMother;
import tv.codely.mooc.courses.domain.CourseNotExist;
import tv.codely.mooc.courses.domain.CourseRepository;
import tv.codely.mooc.enrollments.domain.AlreadyEnrolled;
import tv.codely.mooc.enrollments.domain.Enrollment;
import tv.codely.mooc.enrollments.domain.EnrollmentPolicy;
import tv.codely.mooc.enrollments.domain.EnrollmentRepository;
import tv.codely.mooc.enrollments.domain.StudentLookup;
import tv.codely.mooc.enrollments.domain.StudentNotExist;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.mooc.students.domain.StudentIdMother;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

final class EnrollStudentShould {

    private static final String ENROLLMENT_ID = "e1";

    private final StudentId studentId = StudentIdMother.random();

    private CourseRepository     courseRepository;
    private StudentLookup        studentLookup;
    private EnrollmentRepository enrollmentRepository;
    private EnrollStudent        enrollStudent;

    @BeforeEach
    void setUp() {
        courseRepository     = mock(CourseRepository.class);
        studentLookup        = mock(StudentLookup.class);
        enrollmentRepository = mock(EnrollmentRepository.class);

        enrollStudent = new EnrollStudent(
            courseRepository,
            studentLookup,
            enrollmentRepository,
            new EnrollmentPolicy()
        );
    }

    @Test
    void enroll_student_when_course_and_student_exist() {
        CourseId courseId = CourseIdMother.random();
        givenCourseExists(courseId);
        givenStudentExists();
        when(enrollmentRepository.searchByStudent(studentId)).thenReturn(List.of());

        enrollStudent.enroll(ENROLLMENT_ID, studentId, courseId);

        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository, times(1)).save(captor.capture());

        Enrollment saved = captor.getValue();
        assertEquals(ENROLLMENT_ID, saved.id());
        assertEquals(studentId, saved.studentId());
        assertEquals(courseId, saved.courseId());
    }

    @Test
    void fail_when_course_does_not_exist() {
        CourseId courseId = CourseIdMother.random();
        when(courseRepository.search(courseId)).thenReturn(Optional.empty());

        assertThrows(CourseNotExist.class, () -> enrollStudent.enroll(ENROLLMENT_ID, studentId, courseId));

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void fail_when_student_does_not_exist() {
        CourseId courseId = CourseIdMother.random();
        givenCourseExists(courseId);
        when(studentLookup.exists(studentId)).thenReturn(false);

        assertThrows(StudentNotExist.class, () -> enrollStudent.enroll(ENROLLMENT_ID, studentId, courseId));

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void fail_when_student_is_already_enrolled() {
        CourseId courseId = CourseIdMother.random();
        givenCourseExists(courseId);
        givenStudentExists();
        when(enrollmentRepository.searchByStudent(studentId))
            .thenReturn(List.of(new Enrollment("e0", studentId, courseId)));

        assertThrows(AlreadyEnrolled.class, () -> enrollStudent.enroll(ENROLLMENT_ID, studentId, courseId));

        verify(enrollmentRepository, never()).save(any());
    }

    private void givenCourseExists(CourseId courseId) {
        when(courseRepository.search(courseId)).thenReturn(Optional.of(CourseMother.random()));
    }

    private void givenStudentExists() {
        when(studentLookup.exists(studentId)).thenReturn(true);
    }
}
