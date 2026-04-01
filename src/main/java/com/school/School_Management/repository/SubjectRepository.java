package com.school.School_Management.repository;

import com.school.School_Management.domain.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long>, QuerydslPredicateExecutor<Subject> {
    Optional<Subject> findByIdAndDeletedAtIsNull(Long id);
    List<Subject> findByNameContainingIgnoreCaseAndDeletedAtIsNull(String name);
}
