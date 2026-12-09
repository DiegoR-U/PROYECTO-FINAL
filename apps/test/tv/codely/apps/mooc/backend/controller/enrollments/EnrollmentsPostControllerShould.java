package tv.codely.apps.mooc.backend.controller.enrollments;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tv.codely.mooc.courses.domain.Course;
import tv.codely.mooc.courses.domain.CourseDuration;
import tv.codely.mooc.courses.domain.CourseId;
import tv.codely.mooc.courses.domain.CourseName;
import tv.codely.mooc.courses.domain.CourseRepository;
import tv.codely.mooc.enrollments.application.enroll.EnrollStudent;
import tv.codely.mooc.enrollments.domain.Enrollment;
import tv.codely.mooc.enrollments.domain.EnrollmentPolicy;
import tv.codely.mooc.enrollments.domain.EnrollmentRepository;
import tv.codely.mooc.enrollments.domain.StudentLookup;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.shared.domain.UuidGenerator;
import tv.codely.shared.domain.bus.command.CommandBus;
import tv.codely.shared.domain.bus.query.QueryBus;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

final class EnrollmentsPostControllerShould {

    private static final String ENROLLMENT_ID = "8f2a1c3e-0b6d-4c1e-9a7f-2d3b4c5e6f70";
    private static final String STUDENT_ID    = "3c1b2a4d-5e6f-4a7b-8c9d-0e1f2a3b4c5d";
    private static final String COURSE_ID     = "1aab45ba-3c7a-4344-8936-78466eca77fa";

    private final StudentId studentId = new StudentId(STUDENT_ID);

    private CourseRepository     courseRepository;
    private StudentLookup        studentLookup;
    private EnrollmentRepository enrollmentRepository;
    private MockMvc              mockMvc;

    @BeforeEach
    void setUp() {
        courseRepository     = mock(CourseRepository.class);
        studentLookup        = mock(StudentLookup.class);
        enrollmentRepository = mock(EnrollmentRepository.class);
        UuidGenerator uuidGenerator = mock(UuidGenerator.class);
        when(uuidGenerator.generate()).thenReturn(ENROLLMENT_ID);

        EnrollStudent enrollStudent = new EnrollStudent(
            courseRepository, studentLookup, enrollmentRepository, new EnrollmentPolicy()
        );

        EnrollmentsPostController controller = new EnrollmentsPostController(
            mock(QueryBus.class), mock(CommandBus.class), enrollStudent, uuidGenerator
        );

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void return_201_when_enrollment_is_created() throws Exception {
        givenCourseExists();
        when(studentLookup.exists(studentId)).thenReturn(true);
        when(enrollmentRepository.searchByStudent(studentId)).thenReturn(List.of());

        postEnrollment(STUDENT_ID, COURSE_ID).andExpect(status().isCreated());

        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    void return_404_when_course_does_not_exist() throws Exception {
        when(courseRepository.search(any())).thenReturn(Optional.empty());

        postEnrollment(STUDENT_ID, COURSE_ID).andExpect(status().isNotFound());

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void return_404_when_student_does_not_exist() throws Exception {
        givenCourseExists();
        when(studentLookup.exists(studentId)).thenReturn(false);

        postEnrollment(STUDENT_ID, COURSE_ID).andExpect(status().isNotFound());

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void return_409_when_student_is_already_enrolled() throws Exception {
        givenCourseExists();
        when(studentLookup.exists(studentId)).thenReturn(true);
        when(enrollmentRepository.searchByStudent(studentId))
            .thenReturn(List.of(new Enrollment("e0", studentId, new CourseId(COURSE_ID))));

        postEnrollment(STUDENT_ID, COURSE_ID).andExpect(status().isConflict());

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void return_400_when_course_id_is_invalid() throws Exception {
        postEnrollment(STUDENT_ID, "no-es-un-uuid").andExpect(status().isBadRequest());

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void return_400_when_student_id_is_invalid() throws Exception {
        postEnrollment("no-es-un-uuid", COURSE_ID).andExpect(status().isBadRequest());

        verify(enrollmentRepository, never()).save(any());
    }

    private void givenCourseExists() {
        when(courseRepository.search(any())).thenReturn(Optional.of(
            new Course(new CourseId(COURSE_ID), new CourseName("DDD en Java"), new CourseDuration("5 hours"))
        ));
    }

    private ResultActions postEnrollment(String studentId, String courseId) throws Exception {
        return mockMvc.perform(
            post("/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(String.format("{\"studentId\": \"%s\", \"courseId\": \"%s\"}", studentId, courseId))
        );
    }
}
