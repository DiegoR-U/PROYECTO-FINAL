package tv.codely.apps.backoffice.frontend.controller.students;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import tv.codely.mooc.students.application.register.StudentRegistrar;
import tv.codely.mooc.students.domain.StudentAlreadyExists;

@Controller
public final class StudentsPostWebController {

	private final StudentRegistrar registrar;

	public StudentsPostWebController(StudentRegistrar registrar) {
		this.registrar = registrar;
	}

	@PostMapping("/students")
	public RedirectView index(
		@RequestParam String name,
		@RequestParam(required = false, defaultValue = "") String surname,
		@RequestParam String email,
		RedirectAttributes attributes
	) {
		try {
			registrar.register(name, surname, email);
			attributes.addFlashAttribute("success", "Estudiante registrado correctamente");
		} catch (StudentAlreadyExists | IllegalArgumentException exception) {
			attributes.addFlashAttribute("error", exception.getMessage());
		}

		return new RedirectView("/students");
	}
}
