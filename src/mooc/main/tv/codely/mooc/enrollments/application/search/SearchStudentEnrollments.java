package tv.codely.mooc.enrollments.application.search;

import tv.codely.mooc.enrollments.domain.Enrollment;
import tv.codely.mooc.enrollments.domain.EnrollmentRepository;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.shared.domain.Service;

import java.util.List;

@Service
public final class SearchStudentEnrollments {
    private final EnrollmentRepository repository;

    public SearchStudentEnrollments(EnrollmentRepository repository) {
        this.repository = repository;
    }

    public List<Enrollment> search(StudentId studentId) {
        return repository.searchByStudent(studentId);
    }
}
