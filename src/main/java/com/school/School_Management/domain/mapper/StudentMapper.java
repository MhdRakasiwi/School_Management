package com.school.School_Management.domain.mapper;

import com.school.School_Management.domain.dto.StudentDTO;
import com.school.School_Management.domain.entity.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StudentMapper {
    @Mapping(source = "studentClass.id", target = "classId")
    @Mapping(source = "studentClass.name", target = "className")
    StudentDTO toDto(Student entity);

    @Mapping(source = "classId", target = "studentClass.id")
    Student toEntity(StudentDTO dto);
}
