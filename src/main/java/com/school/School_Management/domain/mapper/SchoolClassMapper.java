package com.school.School_Management.domain.mapper;

import com.school.School_Management.domain.dto.SchoolClassDTO;
import com.school.School_Management.domain.entity.SchoolClass;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SchoolClassMapper {
    SchoolClassDTO toDto(SchoolClass entity);
    SchoolClass toEntity(SchoolClassDTO dto);
}
