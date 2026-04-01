package com.school.School_Management.domain.view;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.school.School_Management.domain.entity.Subject;

@EntityView(Subject.class)
public interface SubjectView {
    @IdMapping
    Long getId();
    String getName();
    String getCode();
}
