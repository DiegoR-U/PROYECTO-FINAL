package tv.codely.apps.backoffice.frontend.controller.enrollments;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import tv.codely.mooc.students.application.StudentResponse;
import tv.codely.mooc.students.application.search_all.AllStudentsSearcher;

@Controller
public final class EnrollmentsGetWebController {

	private final AllStudentsSearcher studentsSearcher;

	public EnrollmentsGetWebController(AllStudentsSearcher studentsSearcher) {
		this.studentsSearcher = studentsSearcher;
	}

	@GetMapping("/enrollments")
	public ModelAndView index() {
		ArrayList<HashMap<String, String>> students = new ArrayList<>();

		for (StudentResponse student : studentsSearcher.search().students()) {
			HashMap<String, String> row = new HashMap<>();
			row.put("id", student.id());
			row.put("name", student.name());
			row.put("surname", student.surname());
			row.put("email", student.email());
			students.add(row);
		}

		HashMap<String, Serializable> model = new HashMap<>();
		model.put("title", "Enrollments");
		model.put("description", "Enrollments - Backoffice");
		model.put("students", students);

		return new ModelAndView("pages/enrollments/enrollments", model);
	}
}
