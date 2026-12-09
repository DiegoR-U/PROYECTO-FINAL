package tv.codely.mooc.enrollments.domain;

import tv.codely.mooc.courses.domain.CourseId;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.shared.domain.Service;

import java.util.List;

@Service
public final class EnrollmentPolicy {

    public void ensureNotEnrolled(List<Enrollment> existing, StudentId studentId, CourseId courseId) {
        if (isAlreadyEnrolled(existing, studentId, courseId)) {
            throw new AlreadyEnrolled(studentId, courseId);
        }
    }

    private boolean isAlreadyEnrolled(List<Enrollment> existing, StudentId studentId, CourseId courseId) {
        return existing.stream()
            .anyMatch(enrollment -> enrollment.matches(studentId, courseId));
    }
}
