package tv.codely.mooc.students.infrastructure;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import tv.codely.mooc.enrollments.domain.StudentLookup;
import tv.codely.mooc.students.domain.Student;
import tv.codely.mooc.students.domain.StudentRepository;
import tv.codely.shared.domain.Service;

@Service
public final class InMemoryStudentRepository implements StudentRepository, StudentLookup {
	private final List<Student> students = new ArrayList<>();

	@Override
	public void save(Student student) {
		students.add(student);
	}

	@Override
	public Optional<Student> searchByEmail(String email) {
		return students.stream().filter(student -> student.email().equalsIgnoreCase(email)).findFirst();
	}

	@Override
	public boolean exists(String studentId) {
		return students.stream().anyMatch(student -> student.id().value().equals(studentId));
	}

	@Override
	public List<Student> searchAll() {
		return new ArrayList<>(students);
	}
}
