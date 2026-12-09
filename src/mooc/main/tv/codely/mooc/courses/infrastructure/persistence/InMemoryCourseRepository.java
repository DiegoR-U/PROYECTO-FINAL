package tv.codely.mooc.courses.infrastructure.persistence;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import tv.codely.mooc.courses.domain.Course;
import tv.codely.mooc.courses.domain.CourseId;
import tv.codely.mooc.courses.domain.CourseRepository;
import tv.codely.shared.domain.criteria.Criteria;
import tv.codely.shared.domain.criteria.Filter;

public final class InMemoryCourseRepository implements CourseRepository {
	private final HashMap<String, Course> courses = new HashMap<>();

	@Override
	public void save(Course course) {
		courses.put(course.id().value(), course);
	}

	public Optional<Course> search(CourseId id) {
		return Optional.ofNullable(courses.get(id.value()));
	}

	@Override
	public List<Course> matching(Criteria criteria) {
		List<Course> result = applyFilters(new ArrayList<>(courses.values()), criteria);
		applyOrder(result, criteria);
		return applyPagination(result, criteria);
	}

	private List<Course> applyFilters(List<Course> source, Criteria criteria) {
		List<Course> result = source;

		for (Filter filter : criteria.filters().filters()) {
			result = filterCourses(result, filter);
		}

		return result;
	}

	private List<Course> filterCourses(List<Course> source, Filter filter) {
		List<Course> filtered = new ArrayList<>();

		for (Course course : source) {
			if (matches(course, filter)) {
				filtered.add(course);
			}
		}

		return filtered;
	}

	private void applyOrder(List<Course> result, Criteria criteria) {
		if (!criteria.order().hasOrder()) {
			return;
		}

		sortCourses(result, criteria.order().orderBy().value(), criteria.order().orderType().isAsc());
	}

	private List<Course> applyPagination(List<Course> result, Criteria criteria) {
		int offset = criteria.offset().orElse(0);

		if (offset >= result.size()) {
			return Collections.emptyList();
		}

		int limit = criteria.limit().orElse(result.size() - offset);
		int end = Math.min(offset + limit, result.size());

		return new ArrayList<>(result.subList(offset, end));
	}

	private boolean matches(Course course, Filter filter) {
		String courseValue = fieldValue(course, filter.field().value());

		if (courseValue == null) {
			return false;
		}

		String expectedValue = filter.value().value();

		return switch (filter.operator()) {
			case EQUAL -> courseValue.equals(expectedValue);
			case NOT_EQUAL -> !courseValue.equals(expectedValue);
			case GT -> courseValue.compareTo(expectedValue) > 0;
			case LT -> courseValue.compareTo(expectedValue) < 0;
			case CONTAINS -> courseValue.contains(expectedValue);
			case NOT_CONTAINS -> !courseValue.contains(expectedValue);
		};
	}

	private String fieldValue(Course course, String field) {
		return switch (field) {
			case "id" -> course.id().value();
			case "name" -> course.name().value();
			case "duration" -> course.duration().value();
			default -> null;
		};
	}

	private void sortCourses(List<Course> courses, String field, boolean ascending) {
		if (!isValidField(field)) {
			return;
		}

		courses.sort((first, second) -> {
			int comparison = fieldValue(first, field).compareTo(fieldValue(second, field));
			return ascending ? comparison : -comparison;
		});
	}

	private boolean isValidField(String field) {
		return field.equals("id") || field.equals("name") || field.equals("duration");
	}
}
