package com.sms.repository;

import com.sms.model.Course;
import com.sms.model.Department;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory thread-safe implementation of CourseRepository.
 */
public class InMemoryCourseRepository implements CourseRepository {
    private final Map<String, Course> courses = new ConcurrentHashMap<>();

    @Override
    public Course save(Course course) {
        if (course == null || course.getCourseCode() == null) {
            throw new IllegalArgumentException("Course and Course Code cannot be null");
        }
        courses.put(course.getCourseCode().trim().toUpperCase(), course);
        return course;
    }

    @Override
    public Optional<Course> findByCode(String courseCode) {
        if (courseCode == null) return Optional.empty();
        return Optional.ofNullable(courses.get(courseCode.trim().toUpperCase()));
    }

    @Override
    public List<Course> findAll() {
        return new ArrayList<>(courses.values());
    }

    @Override
    public List<Course> findByDepartment(Department department) {
        if (department == null) return List.of();
        return courses.values().stream()
                .filter(c -> c.getDepartment() == department)
                .collect(Collectors.toList());
    }

    @Override
    public List<Course> searchByNameOrCode(String keyword) {
        if (keyword == null || keyword.isBlank()) return findAll();
        String query = keyword.trim().toLowerCase();
        return courses.values().stream()
                .filter(c -> c.getCourseCode().toLowerCase().contains(query) ||
                             c.getCourseName().toLowerCase().contains(query) ||
                             c.getInstructor().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    @Override
    public boolean deleteByCode(String courseCode) {
        if (courseCode == null) return false;
        return courses.remove(courseCode.trim().toUpperCase()) != null;
    }

    @Override
    public boolean existsByCode(String courseCode) {
        if (courseCode == null) return false;
        return courses.containsKey(courseCode.trim().toUpperCase());
    }

    @Override
    public int count() {
        return courses.size();
    }

    @Override
    public void clear() {
        courses.clear();
    }
}
