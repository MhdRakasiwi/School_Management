package com.school.School_Management.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleDTO {
    private Long id;
    private Long classId;
    private String className;
    private Long teacherId;
    private String teacherName;
    private Long subjectId;
    private String subjectName;
    private String day;
    private LocalTime startTime;
    private LocalTime endTime;
}
