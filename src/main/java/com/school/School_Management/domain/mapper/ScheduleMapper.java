package com.school.School_Management.domain.mapper;

import com.school.School_Management.domain.dto.ScheduleDTO;
import com.school.School_Management.domain.entity.Schedule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ScheduleMapper {
    @Mapping(source = "scheduleClass.id", target = "classId")
    @Mapping(source = "scheduleClass.name", target = "className")
    @Mapping(source = "teacher.id", target = "teacherId")
    @Mapping(source = "teacher.name", target = "teacherName")
    @Mapping(source = "subject.id", target = "subjectId")
    @Mapping(source = "subject.name", target = "subjectName")
    ScheduleDTO toDto(Schedule entity);

    @Mapping(source = "classId", target = "scheduleClass.id")
    @Mapping(source = "teacherId", target = "teacher.id")
    @Mapping(source = "subjectId", target = "subject.id")
    Schedule toEntity(ScheduleDTO dto);
}
