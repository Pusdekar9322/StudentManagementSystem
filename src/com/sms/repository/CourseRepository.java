package com.sms.repository;

import com.sms.model.Course;
import com.sms.model.Department;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing Course entity persistence.
 */
public interface CourseRepository {
    Course save(Course course);
    Optional<Course> findByCode(String courseCode);
    List<Course> findAll();
    List<Course> findByDepartment(Department department);
    List<Course> searchByNameOrCode(String keyword);
    boolean deleteByCode(String courseCode);
    boolean existsByCode(String courseCode);
    int count();
    void clear();
}
