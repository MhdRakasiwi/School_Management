package com.school.School_Management.domain.view;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.school.School_Management.domain.entity.Teacher;

@EntityView(Teacher.class)
public interface TeacherView {
    @IdMapping
    Long getId();
    String getName();
    String getNip();
    String getDepartment();
}
