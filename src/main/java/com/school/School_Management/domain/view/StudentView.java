package com.school.School_Management.domain.view;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.blazebit.persistence.view.Mapping;
import com.school.School_Management.domain.entity.Student;

@EntityView(Student.class)
public interface StudentView {
    @IdMapping
    Long getId();
    String getName();
    String getNis();

    @Mapping("studentClass.name")
    String getStudentClassName();
}
