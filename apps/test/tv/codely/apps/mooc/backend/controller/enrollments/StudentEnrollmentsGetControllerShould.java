package tv.codely.apps.mooc.backend.controller.enrollments;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tv.codely.mooc.courses.domain.CourseId;
import tv.codely.mooc.enrollments.application.search.SearchStudentEnrollments;
import tv.codely.mooc.enrollments.domain.Enrollment;
import tv.codely.mooc.enrollments.domain.EnrollmentRepository;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.shared.domain.bus.command.CommandBus;
import tv.codely.shared.domain.bus.query.QueryBus;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

final class StudentEnrollmentsGetControllerShould {

    private static final String STUDENT_ID = "3c1b2a4d-5e6f-4a7b-8c9d-0e1f2a3b4c5d";
    private static final String COURSE_ID  = "1aab45ba-3c7a-4344-8936-78466eca77fa";

    private final StudentId studentId = new StudentId(STUDENT_ID);

    private EnrollmentRepository repository;
    private MockMvc              mockMvc;

    @BeforeEach
    void setUp() {
        repository = mock(EnrollmentRepository.class);

        StudentEnrollmentsGetController controller = new StudentEnrollmentsGetController(
            mock(QueryBus.class), mock(CommandBus.class), new SearchStudentEnrollments(repository)
        );

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void return_the_enrollments_of_a_student() throws Exception {
        when(repository.searchByStudent(studentId))
            .thenReturn(List.of(new Enrollment("e1", studentId, new CourseId(COURSE_ID))));

        mockMvc.perform(get("/students/" + STUDENT_ID + "/enrollments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value("e1"))
            .andExpect(jsonPath("$[0].studentId").value(STUDENT_ID))
            .andExpect(jsonPath("$[0].courseId").value(COURSE_ID));
    }

    @Test
    void return_empty_list_when_student_has_no_enrollments() throws Exception {
        when(repository.searchByStudent(studentId)).thenReturn(List.of());

        mockMvc.perform(get("/students/" + STUDENT_ID + "/enrollments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void return_400_when_student_id_is_invalid() throws Exception {
        mockMvc.perform(get("/students/no-es-un-uuid/enrollments"))
            .andExpect(status().isBadRequest());
    }
}
