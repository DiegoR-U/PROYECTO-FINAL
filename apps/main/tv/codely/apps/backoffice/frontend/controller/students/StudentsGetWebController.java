package tv.codely.apps.backoffice.frontend.controller.students;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import tv.codely.mooc.students.application.StudentResponse;
import tv.codely.mooc.students.application.search_all.AllStudentsSearcher;

@Controller
public final class StudentsGetWebController {

	private final AllStudentsSearcher searcher;

	public StudentsGetWebController(AllStudentsSearcher searcher) {
		this.searcher = searcher;
	}

	@GetMapping("/students")
	public ModelAndView index() {
		ArrayList<HashMap<String, String>> students = new ArrayList<>();

		for (StudentResponse student : searcher.search().students()) {
			HashMap<String, String> row = new HashMap<>();
			row.put("id", student.id());
			row.put("name", student.name());
			row.put("surname", student.surname());
			row.put("email", student.email());
			students.add(row);
		}

		HashMap<String, Serializable> model = new HashMap<>();
		model.put("title", "Students");
		model.put("description", "Students - Backoffice");
		model.put("students", students);

		return new ModelAndView("pages/students/students", model);
	}
}
