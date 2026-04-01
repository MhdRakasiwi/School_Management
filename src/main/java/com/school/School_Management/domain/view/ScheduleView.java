package com.school.School_Management.domain.view;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.blazebit.persistence.view.Mapping;
import com.school.School_Management.domain.entity.Schedule;

@EntityView(Schedule.class)
public interface ScheduleView {
    @IdMapping
    Long getId();
    String getDay();
    java.time.LocalTime getStartTime();
    java.time.LocalTime getEndTime();
    
    @Mapping("teacher.name")
    String getTeacherName();
    
    @Mapping("subject.name")
    String getSubjectName();
    
    @Mapping("scheduleClass.name")
    String getClassName();
}
