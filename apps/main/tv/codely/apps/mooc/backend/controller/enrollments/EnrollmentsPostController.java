package tv.codely.apps.mooc.backend.controller.enrollments;

import java.util.HashMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import tv.codely.mooc.courses.domain.CourseId;
import tv.codely.mooc.courses.domain.CourseNotExist;
import tv.codely.mooc.enrollments.application.enroll.EnrollStudent;
import tv.codely.mooc.enrollments.domain.AlreadyEnrolled;
import tv.codely.mooc.enrollments.domain.StudentNotExist;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.shared.domain.DomainError;
import tv.codely.shared.domain.UuidGenerator;
import tv.codely.shared.domain.bus.command.CommandBus;
import tv.codely.shared.domain.bus.query.QueryBus;
import tv.codely.shared.infrastructure.spring.ApiController;

@RestController
public final class EnrollmentsPostController extends ApiController {

    private final EnrollStudent enrollStudent;
    private final UuidGenerator uuidGenerator;

    public EnrollmentsPostController(
        QueryBus queryBus,
        CommandBus commandBus,
        EnrollStudent enrollStudent,
        UuidGenerator uuidGenerator
    ) {
        super(queryBus, commandBus);
        this.enrollStudent = enrollStudent;
        this.uuidGenerator = uuidGenerator;
    }

    @PostMapping("/enrollments")
    public ResponseEntity<String> index(@RequestBody EnrollmentRequest request) {
        try {
            enrollStudent.enroll(
                uuidGenerator.generate(),
                new StudentId(request.studentId()),
                new CourseId(request.courseId())
            );
            return new ResponseEntity<>("Student enrolled successfully", HttpStatus.CREATED);

        } catch (CourseNotExist | StudentNotExist exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());

        } catch (AlreadyEnrolled exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());

        } catch (IllegalArgumentException | NullPointerException exception) {
            return ResponseEntity.badRequest().body("Invalid studentId or courseId");
        }
    }

    @Override
    public HashMap<Class<? extends DomainError>, HttpStatus> errorMapping() {
        return new HashMap<>();
    }
}

final class EnrollmentRequest {

    private String studentId;
    private String courseId;

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    String studentId() {
        return studentId;
    }

    String courseId() {
        return courseId;
    }
}
