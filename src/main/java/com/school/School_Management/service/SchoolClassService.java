package com.school.School_Management.service;

import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;
import jakarta.persistence.EntityManager;
import com.querydsl.core.types.Predicate;
import com.school.School_Management.domain.dto.SchoolClassDTO;
import com.school.School_Management.domain.entity.SchoolClass;
import com.school.School_Management.domain.mapper.SchoolClassMapper;
import com.school.School_Management.domain.view.SchoolClassView;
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
public class SchoolClassService {

    private final SchoolClassRepository schoolClassRepository;
    private final SchoolClassMapper schoolClassMapper;
    private final AuditService auditService;
    private final CriteriaBuilderFactory cbf;
    private final EntityViewManager evm;
    private final EntityManager entityManager;

    public Page<SchoolClassDTO> findAll(String search, Pageable pageable) {
        var cb = cbf.create(entityManager, SchoolClass.class);
        if (search != null && !search.isEmpty()) {
            cb.where("name").like(false).value("%" + search + "%").noEscape();
        }
        cb.where("deletedAt").isNull();

        var setting = EntityViewSetting.create(SchoolClassView.class, (int) pageable.getOffset(), pageable.getPageSize());
        for (Sort.Order order : pageable.getSort()) {
            String property = order.getProperty().replace("[", "").replace("]", "").replace("\"", "").replace("'", "");
            cb.orderBy(property, order.isAscending());
        }
        cb.orderByAsc("id");

        var paginatedQuery = evm.applySetting(setting, cb);
        com.blazebit.persistence.PagedList<SchoolClassView> pagedList = paginatedQuery.getResultList();
        List<SchoolClassView> views = pagedList;
        long total = pagedList.getTotalSize();

        List<SchoolClassDTO> dtos = views.stream()
                .map(v -> SchoolClassDTO.builder()
                        .id(v.getId())
                        .name(v.getName())
                        .capacity(v.getCapacity())
                        .studentCount(v.getStudentCount())
                        .build())
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, total);
    }

    public SchoolClassDTO findById(Long id) {
        return schoolClassRepository.findByIdAndDeletedAtIsNull(id)
                .map(schoolClassMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Class not found"));
    }

    @Transactional
    public SchoolClassDTO create(SchoolClassDTO dto) {
        SchoolClass schoolClass = schoolClassMapper.toEntity(dto);
        SchoolClass saved = schoolClassRepository.save(schoolClass);
        auditService.log("SchoolClass", saved.getId(), "CREATE", null, saved.toString());
        return schoolClassMapper.toDto(saved);
    }

    @Transactional
    public SchoolClassDTO update(Long id, SchoolClassDTO dto) {
        SchoolClass schoolClass = schoolClassRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        String oldContent = schoolClass.toString();
        schoolClass.setName(dto.getName());
        schoolClass.setCapacity(dto.getCapacity());
        
        SchoolClass updated = schoolClassRepository.save(schoolClass);
        auditService.log("SchoolClass", updated.getId(), "UPDATE", oldContent, updated.toString());
        return schoolClassMapper.toDto(updated);
    }

    @Transactional
    public void delete(Long id) {
        SchoolClass schoolClass = schoolClassRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        String oldContent = schoolClass.toString();
        schoolClass.setDeletedAt(LocalDateTime.now());
        schoolClassRepository.save(schoolClass);
        auditService.log("SchoolClass", id, "DELETE", oldContent, "SOFT DELETE");
    }
    public List<SchoolClassDTO> getAutocomplete(String query) {
        if (query == null || query.length() < 3) {
            return List.of();
        }
        return schoolClassRepository.findByNameContainingIgnoreCaseAndDeletedAtIsNull(query)
                .stream()
                .limit(10)
                .map(schoolClassMapper::toDto)
                .collect(Collectors.toList());
    }
}
