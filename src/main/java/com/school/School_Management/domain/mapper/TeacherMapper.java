package com.school.School_Management.domain.mapper;

import com.school.School_Management.domain.dto.TeacherDTO;
import com.school.School_Management.domain.entity.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TeacherMapper {
    TeacherDTO toDto(Teacher entity);
    Teacher toEntity(TeacherDTO dto);
}
