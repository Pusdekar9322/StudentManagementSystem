package com.sms.repository;

import com.sms.model.Department;
import com.sms.model.Student;
import com.sms.model.StudentStatus;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing Student entity persistence.
 */
public interface StudentRepository {
    Student save(Student student);
    Optional<Student> findById(String id);
    Optional<Student> findByEmail(String email);
    List<Student> findAll();
    List<Student> findByDepartment(Department department);
    List<Student> findByStatus(StudentStatus status);
    List<Student> searchByName(String keyword);
    boolean deleteById(String id);
    boolean existsById(String id);
    boolean existsByEmail(String email);
    int count();
    void clear();
}
