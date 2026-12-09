package tv.codely.mooc.enrollments.infrastructure;

import tv.codely.mooc.enrollments.domain.StudentLookup;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.mooc.students.domain.StudentRepository;
import tv.codely.shared.domain.Service;

@Service
public final class StudentRepositoryLookup implements StudentLookup {
    private final StudentRepository repository;

    public StudentRepositoryLookup(StudentRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean exists(StudentId studentId) {
        return repository.searchAll().stream()
            .anyMatch(student -> student.id().equals(studentId));
    }
}
