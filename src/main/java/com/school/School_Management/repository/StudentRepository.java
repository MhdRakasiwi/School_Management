package com.school.School_Management.repository;

import com.school.School_Management.domain.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, QuerydslPredicateExecutor<Student> {
    Optional<Student> findByIdAndDeletedAtIsNull(Long id);
    long countByStudentClassIdAndDeletedAtIsNull(Long classId);
    
    List<Student> findByNameContainingIgnoreCaseAndDeletedAtIsNull(String name);
}
