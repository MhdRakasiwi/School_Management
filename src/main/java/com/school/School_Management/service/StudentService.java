package com.school.School_Management.service;

import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import jakarta.persistence.EntityManager;
import com.blazebit.persistence.view.EntityViewSetting;
import com.querydsl.core.types.Predicate;
import com.school.School_Management.domain.dto.StudentDTO;
import com.school.School_Management.domain.entity.SchoolClass;
import com.school.School_Management.domain.entity.Student;
import com.school.School_Management.domain.mapper.StudentMapper;
import com.school.School_Management.domain.view.StudentView;
import com.school.School_Management.repository.StudentRepository;
import com.school.School_Management.repository.SchoolClassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final StudentMapper studentMapper;
    private final AuditService auditService;
    private final CriteriaBuilderFactory cbf;
    private final EntityViewManager evm;
    private final EntityManager entityManager;

    public Page<StudentDTO> findAll(String search, Pageable pageable) {
        var cb = cbf.create(entityManager, Student.class);
        if (search != null && !search.isEmpty()) {
            cb.where("name").like(false).value("%" + search + "%").noEscape();
        }
        cb.where("deletedAt").isNull();

        var setting = EntityViewSetting.create(StudentView.class, (int) pageable.getOffset(), pageable.getPageSize());
        for (Sort.Order order : pageable.getSort()) {
            String property = order.getProperty().replace("[", "").replace("]", "").replace("\"", "").replace("'", "");
            cb.orderBy(property, order.isAscending());
        }
        cb.orderByAsc("id");

        List<StudentView> views = evm.applySetting(setting, cb).getResultList();
        long total = cb.getCountQuery().getSingleResult();

        List<StudentDTO> dtos = views.stream()
                .map(v -> StudentDTO.builder()
                        .id(v.getId())
                        .name(v.getName())
                        .nis(v.getNis())
                        .className(v.getStudentClassName())
                        .build())
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, total);
    }

    public StudentDTO findById(Long id) {
        return studentRepository.findByIdAndDeletedAtIsNull(id)
                .map(studentMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    @Transactional
    public StudentDTO create(StudentDTO dto) {
        SchoolClass clazz = schoolClassRepository.findByIdAndDeletedAtIsNull(dto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        long studentCount = studentRepository.countByStudentClassIdAndDeletedAtIsNull(clazz.getId());
        if (studentCount >= clazz.getCapacity()) {
            throw new RuntimeException("Class capacity reached (max " + clazz.getCapacity() + ")");
        }

        Student student = studentMapper.toEntity(dto);
        student.setStudentClass(clazz);
        Student saved = studentRepository.save(student);

        auditService.log("Student", saved.getId(), "CREATE", null, saved.getName());
        return studentMapper.toDto(saved);
    }

    @Transactional
    public StudentDTO update(Long id, StudentDTO dto) {
        Student student = studentRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        SchoolClass clazz = schoolClassRepository.findByIdAndDeletedAtIsNull(dto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        if (!student.getStudentClass().getId().equals(clazz.getId())) {
            long studentCount = studentRepository.countByStudentClassIdAndDeletedAtIsNull(clazz.getId());
            if (studentCount >= clazz.getCapacity()) {
                throw new RuntimeException("New class capacity reached");
            }
        }

        String oldContent = student.toString();
        student.setName(dto.getName());
        student.setNis(dto.getNis());
        student.setStudentClass(clazz);
        
        Student updated = studentRepository.save(student);
        auditService.log("Student", updated.getId(), "UPDATE", oldContent, updated.toString());
        return studentMapper.toDto(updated);
    }

    @Transactional
    public void delete(Long id) {
        Student student = studentRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        String oldContent = student.toString();
        student.setDeletedAt(LocalDateTime.now());
        studentRepository.save(student);
        auditService.log("Student", id, "DELETE", oldContent, "SOFT DELETE");
    }
    public List<StudentDTO> getAutocomplete(String query) {
        if (query == null || query.length() < 3) {
            return List.of();
        }
        return studentRepository.findByNameContainingIgnoreCaseAndDeletedAtIsNull(query)
                .stream()
                .limit(10)
                .map(studentMapper::toDto)
                .collect(Collectors.toList());
    }
}
