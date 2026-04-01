package com.school.School_Management.domain.mapper;

import com.school.School_Management.domain.dto.SubjectDTO;
import com.school.School_Management.domain.entity.Subject;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SubjectMapper {
    SubjectDTO toDto(Subject entity);
    Subject toEntity(SubjectDTO dto);
}
