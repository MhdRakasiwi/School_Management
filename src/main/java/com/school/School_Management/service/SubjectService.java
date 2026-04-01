package com.school.School_Management.service;

import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;
import jakarta.persistence.EntityManager;
import com.querydsl.core.types.Predicate;
import com.school.School_Management.domain.dto.SubjectDTO;
import com.school.School_Management.domain.entity.Subject;
import com.school.School_Management.domain.mapper.SubjectMapper;
import com.school.School_Management.domain.view.SubjectView;
import com.school.School_Management.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final SubjectMapper subjectMapper;
    private final AuditService auditService;
    private final CriteriaBuilderFactory cbf;
    private final EntityViewManager evm;
    private final EntityManager entityManager;

    public Page<SubjectDTO> findAll(String search, Pageable pageable) {
        var cb = cbf.create(entityManager, Subject.class);
        if (search != null && !search.isEmpty()) {
            cb.where("name").like(false).value("%" + search + "%").noEscape();
        }
        cb.where("deletedAt").isNull();

        var setting = EntityViewSetting.create(SubjectView.class, (int) pageable.getOffset(), pageable.getPageSize());
        for (Sort.Order order : pageable.getSort()) {
            String property = order.getProperty().replace("[", "").replace("]", "").replace("\"", "").replace("'", "");
            cb.orderBy(property, order.isAscending());
        }
        cb.orderByAsc("id");

        List<SubjectView> views = evm.applySetting(setting, cb).getResultList();
        long total = cb.getCountQuery().getSingleResult();

        List<SubjectDTO> dtos = views.stream()
                .map(v -> SubjectDTO.builder()
                        .id(v.getId())
                        .name(v.getName())
                        .code(v.getCode())
                        .build())
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, total);
    }

    public SubjectDTO findById(Long id) {
        return subjectRepository.findByIdAndDeletedAtIsNull(id)
                .map(subjectMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
    }

    @Transactional
    public SubjectDTO create(SubjectDTO dto) {
        Subject subject = subjectMapper.toEntity(dto);
        Subject saved = subjectRepository.save(subject);
        auditService.log("Subject", saved.getId(), "CREATE", null, saved.toString());
        return subjectMapper.toDto(saved);
    }

    @Transactional
    public SubjectDTO update(Long id, SubjectDTO dto) {
        Subject subject = subjectRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        
        String oldContent = subject.toString();
        subject.setName(dto.getName());
        subject.setCode(dto.getCode());
        
        Subject updated = subjectRepository.save(subject);
        auditService.log("Subject", updated.getId(), "UPDATE", oldContent, updated.toString());
        return subjectMapper.toDto(updated);
    }

    @Transactional
    public void delete(Long id) {
        Subject subject = subjectRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        
        String oldContent = subject.toString();
        subject.setDeletedAt(LocalDateTime.now());
        subjectRepository.save(subject);
        auditService.log("Subject", id, "DELETE", oldContent, "SOFT DELETE");
    }

    public List<SubjectDTO> autocomplete(String search, int limit) {
        if (search == null || search.length() < 3) {
            return List.of();
        }
        return subjectRepository.findByNameContainingIgnoreCaseAndDeletedAtIsNull(search)
                .stream()
                .limit(limit > 0 ? Math.min(limit, 10) : 10)
                .map(subjectMapper::toDto)
                .collect(Collectors.toList());
    }
}
