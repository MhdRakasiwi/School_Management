package com.school.School_Management.domain.view;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.blazebit.persistence.view.Mapping;
import com.school.School_Management.domain.entity.SchoolClass;

@EntityView(SchoolClass.class)
public interface SchoolClassView {
    @IdMapping
    Long getId();
    String getName();
    Integer getCapacity();
    
    @Mapping("size(students)")
    Long getStudentCount();
}
