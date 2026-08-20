package com.sms.repository;

import com.sms.model.Department;
import com.sms.model.Student;
import com.sms.model.StudentStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory thread-safe implementation of StudentRepository.
 */
public class InMemoryStudentRepository implements StudentRepository {
    private final Map<String, Student> students = new ConcurrentHashMap<>();

    @Override
    public Student save(Student student) {
        if (student == null || student.getId() == null) {
            throw new IllegalArgumentException("Student and Student ID cannot be null");
        }
        students.put(student.getId().trim().toUpperCase(), student);
        return student;
    }

    @Override
    public Optional<Student> findById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(students.get(id.trim().toUpperCase()));
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return students.values().stream()
                .filter(s -> s.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }

    @Override
    public List<Student> findAll() {
        return new ArrayList<>(students.values());
    }

    @Override
    public List<Student> findByDepartment(Department department) {
        if (department == null) return List.of();
        return students.values().stream()
                .filter(s -> s.getDepartment() == department)
                .collect(Collectors.toList());
    }

    @Override
    public List<Student> findByStatus(StudentStatus status) {
        if (status == null) return List.of();
        return students.values().stream()
                .filter(s -> s.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public List<Student> searchByName(String keyword) {
        if (keyword == null || keyword.isBlank()) return findAll();
        String query = keyword.trim().toLowerCase();
        return students.values().stream()
                .filter(s -> s.getFullName().toLowerCase().contains(query) ||
                             s.getFirstName().toLowerCase().contains(query) ||
                             s.getLastName().toLowerCase().contains(query) ||
                             s.getId().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) return false;
        return students.remove(id.trim().toUpperCase()) != null;
    }

    @Override
    public boolean existsById(String id) {
        if (id == null) return false;
        return students.containsKey(id.trim().toUpperCase());
    }

    @Override
    public boolean existsByEmail(String email) {
        if (email == null) return false;
        return students.values().stream()
                .anyMatch(s -> s.getEmail().equalsIgnoreCase(email.trim()));
    }

    @Override
    public int count() {
        return students.size();
    }

    @Override
    public void clear() {
        students.clear();
    }
}
