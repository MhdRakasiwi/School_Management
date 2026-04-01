package com.school.School_Management.repository;

import com.school.School_Management.domain.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long>, QuerydslPredicateExecutor<Teacher> {
    
    Page<Teacher> findAllByDeletedAtIsNull(Pageable pageable);

    Page<Teacher> findByNameContainingIgnoreCaseAndDeletedAtIsNull(String name, Pageable pageable);

    Optional<Teacher> findByNipAndDeletedAtIsNull(String nip);

    List<Teacher> findByNameContainingIgnoreCaseAndDeletedAtIsNull(String name);
    
    Optional<Teacher> findByIdAndDeletedAtIsNull(Long id);
}
