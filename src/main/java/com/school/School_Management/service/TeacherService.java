package com.school.School_Management.service;

import com.school.School_Management.domain.dto.TeacherDTO;
import com.school.School_Management.domain.entity.Teacher;
import com.school.School_Management.domain.mapper.TeacherMapper;
import com.school.School_Management.repository.TeacherRepository;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.school.School_Management.domain.view.TeacherView;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final TeacherMapper teacherMapper;
    private final AuditService auditService;
    private final CriteriaBuilderFactory cbf;
    private final EntityViewManager evm;
    private final EntityManager entityManager;

    @Transactional
    public TeacherDTO create(TeacherDTO dto) {
        if (teacherRepository.findByNipAndDeletedAtIsNull(dto.getNip()).isPresent()) {
            throw new RuntimeException("NIP already exists");
        }
        Teacher teacher = teacherMapper.toEntity(dto);
        teacher.setId(null); // Ensure creation, ignore any ID passed in DTO for POST
        teacher = teacherRepository.save(teacher);
        auditService.log("Teacher", teacher.getId(), "CREATE", null, teacher.getName());
        return teacherMapper.toDto(teacher);
    }

    public Page<TeacherDTO> findAll(String search, Pageable pageable) {
        // Optimized fetching using Blaze Persistence Entity View
        var cb = cbf.create(entityManager, Teacher.class);
        
        if (search != null && !search.isEmpty()) {
            cb.where("name").like(false).value("%" + search + "%").noEscape();
        }
        cb.where("deletedAt").isNull();
        
        var setting = com.blazebit.persistence.view.EntityViewSetting.create(TeacherView.class, (int) pageable.getOffset(), pageable.getPageSize());
        for (Sort.Order order : pageable.getSort()) {
            String property = order.getProperty().replace("[", "").replace("]", "").replace("\"", "").replace("'", "");
            cb.orderBy(property, order.isAscending());
        }
        cb.orderByAsc("id");

        List<TeacherView> views = evm.applySetting(setting, cb).getResultList();
        long total = cb.getCountQuery().getSingleResult();

        List<TeacherDTO> dtos = views.stream()
                .map(v -> TeacherDTO.builder()
                        .id(v.getId())
                        .name(v.getName())
                        .nip(v.getNip())
                        .department(v.getDepartment())
                        .build())
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, total);
    }

    public TeacherDTO findById(Long id) {
        return teacherRepository.findByIdAndDeletedAtIsNull(id)
                .map(teacherMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
    }

    @Transactional
    public TeacherDTO update(Long id, TeacherDTO dto) {
        Teacher teacher = teacherRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        
        String oldName = teacher.getName();
        teacher.setName(dto.getName());
        teacher.setNip(dto.getNip());
        teacher.setDepartment(dto.getDepartment());
        
        teacher = teacherRepository.save(teacher);
        auditService.log("Teacher", teacher.getId(), "UPDATE", oldName, teacher.getName());
        return teacherMapper.toDto(teacher);
    }

    @Transactional
    public void delete(Long id) {
        Teacher teacher = teacherRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        teacher.setDeletedAt(LocalDateTime.now());
        teacherRepository.save(teacher);
        auditService.log("Teacher", teacher.getId(), "DELETE", teacher.getName(), null);
    }
    public List<TeacherDTO> getAutocomplete(String query) {
        if (query == null || query.length() < 3) {
            return List.of();
        }
        return teacherRepository.findByNameContainingIgnoreCaseAndDeletedAtIsNull(query)
                .stream()
                .limit(10)
                .map(teacherMapper::toDto)
                .collect(Collectors.toList());
    }
}
