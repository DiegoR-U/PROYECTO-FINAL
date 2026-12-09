package tv.codely.apps.backoffice.frontend.controller.enrollments;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import tv.codely.mooc.courses.domain.CourseId;
import tv.codely.mooc.courses.domain.CourseNotExist;
import tv.codely.mooc.enrollments.application.enroll.EnrollStudent;
import tv.codely.mooc.enrollments.domain.AlreadyEnrolled;
import tv.codely.mooc.enrollments.domain.StudentNotExist;
import tv.codely.shared.domain.UuidGenerator;

@Controller
public final class EnrollmentsPostWebController {

	private final EnrollStudent enrollStudent;
	private final UuidGenerator uuidGenerator;

	public EnrollmentsPostWebController(EnrollStudent enrollStudent, UuidGenerator uuidGenerator) {
		this.enrollStudent = enrollStudent;
		this.uuidGenerator = uuidGenerator;
	}

	@PostMapping("/enrollments")
	public RedirectView index(
		@RequestParam String studentId,
		@RequestParam String courseId,
		RedirectAttributes attributes
	) {
		try {
			enrollStudent.enroll(uuidGenerator.generate(), studentId, new CourseId(courseId));
			attributes.addFlashAttribute("success", "Inscripción realizada correctamente");
		} catch (AlreadyEnrolled | StudentNotExist | CourseNotExist | IllegalArgumentException exception) {
			attributes.addFlashAttribute("error", exception.getMessage());
		}

		return new RedirectView("/enrollments");
	}
}
