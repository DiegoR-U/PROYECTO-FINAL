package tv.codely.mooc.enrollments.domain;

import tv.codely.mooc.courses.domain.CourseId;
import tv.codely.mooc.students.domain.StudentId;

public final class Enrollment {
    private final String    id;
    private final StudentId studentId;
    private final CourseId  courseId;

    public Enrollment(String id, StudentId studentId, CourseId courseId) {
        this.id        = requireNotBlank(id);
        this.studentId = requireNotNull(studentId, "studentId");
        this.courseId  = requireNotNull(courseId, "courseId");
    }

    private Enrollment() {
        id        = null;
        studentId = null;
        courseId  = null;
    }

    private static String requireNotBlank(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("id cannot be empty.");
        }
        return value;
    }

    private static <T> T requireNotNull(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " cannot be null.");
        }
        return value;
    }

    public String id() {
        return id;
    }

    public StudentId studentId() {
        return studentId;
    }

    public CourseId courseId() {
        return courseId;
    }

    public boolean matches(StudentId studentId, CourseId courseId) {
        return this.studentId.equals(studentId) && this.courseId.equals(courseId);
    }
}
