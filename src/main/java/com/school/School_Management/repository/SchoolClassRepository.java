package com.school.School_Management.repository;

import com.school.School_Management.domain.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long>, QuerydslPredicateExecutor<SchoolClass> {
    Optional<SchoolClass> findByIdAndDeletedAtIsNull(Long id);
    
    List<SchoolClass> findByNameContainingIgnoreCaseAndDeletedAtIsNull(String name);
}
