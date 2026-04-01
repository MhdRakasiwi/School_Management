package com.school.School_Management.repository;

import com.school.School_Management.domain.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long>, QuerydslPredicateExecutor<Schedule> {
    
    Optional<Schedule> findByIdAndDeletedAtIsNull(Long id);
    
    @Query("SELECT s FROM Schedule s WHERE s.teacher.id = :teacherId AND s.day = :day AND s.deletedAt IS NULL " +
           "AND ((s.startTime < :endTime AND s.endTime > :startTime))")
    List<Schedule> findConflictingTeacherSchedules(@Param("teacherId") Long teacherId, 
                                                  @Param("day") String day, 
                                                  @Param("startTime") LocalTime startTime, 
                                                  @Param("endTime") LocalTime endTime);

    @Query("SELECT s FROM Schedule s WHERE s.scheduleClass.id = :classId AND s.day = :day AND s.deletedAt IS NULL " +
           "AND ((s.startTime < :endTime AND s.endTime > :startTime))")
    List<Schedule> findConflictingClassSchedules(@Param("classId") Long classId, 
                                                @Param("day") String day, 
                                                @Param("startTime") LocalTime startTime, 
                                                @Param("endTime") LocalTime endTime);
}
