package com.school.School_Management.service;

import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;
import jakarta.persistence.EntityManager;
import com.querydsl.core.types.Predicate;
import com.school.School_Management.domain.dto.ScheduleDTO;
import com.school.School_Management.domain.entity.Schedule;
import com.school.School_Management.domain.entity.SchoolClass;
import com.school.School_Management.domain.entity.Subject;
import com.school.School_Management.domain.entity.Teacher;
import com.school.School_Management.domain.mapper.ScheduleMapper;
import com.school.School_Management.domain.view.ScheduleView;
import com.school.School_Management.infrastructure.socket.SocketService;
import com.school.School_Management.repository.ScheduleRepository;
import com.school.School_Management.repository.SchoolClassRepository;
import com.school.School_Management.repository.SubjectRepository;
import com.school.School_Management.repository.TeacherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final ScheduleMapper scheduleMapper;
    private final AuditService auditService;
    private final SocketService socketService;
    private final CriteriaBuilderFactory cbf;
    private final EntityViewManager evm;
    private final EntityManager entityManager;

    public Page<ScheduleDTO> findAll(String search, Pageable pageable) {
        var cb = cbf.create(entityManager, Schedule.class);
        if (search != null && !search.isEmpty()) {
            cb.where("scheduleClass.name").like(false).value("%" + search + "%").noEscape();
        }
        cb.where("deletedAt").isNull();

        var setting = EntityViewSetting.create(ScheduleView.class, (int) pageable.getOffset(), pageable.getPageSize());
        for (Sort.Order order : pageable.getSort()) {
            String property = order.getProperty().replace("[", "").replace("]", "").replace("\"", "").replace("'", "");
            cb.orderBy(property, order.isAscending());
        }
        cb.orderByAsc("id");

        List<ScheduleView> views = evm.applySetting(setting, cb).getResultList();
        long total = cb.getCountQuery().getSingleResult();

        List<ScheduleDTO> dtos = views.stream()
                .map(v -> ScheduleDTO.builder()
                        .id(v.getId())
                        .day(v.getDay())
                        .startTime(v.getStartTime())
                        .endTime(v.getEndTime())
                        .teacherName(v.getTeacherName())
                        .subjectName(v.getSubjectName())
                        .className(v.getClassName())
                        .build())
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, total);
    }

    public ScheduleDTO findById(Long id) {
        return scheduleRepository.findByIdAndDeletedAtIsNull(id)
                .map(scheduleMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
    }

    @Transactional
    public ScheduleDTO create(ScheduleDTO dto) {
        validateSchedule(dto, null);

        Schedule schedule = scheduleMapper.toEntity(dto);
        
        Teacher teacher = teacherRepository.findByIdAndDeletedAtIsNull(dto.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        Subject subject = subjectRepository.findByIdAndDeletedAtIsNull(dto.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        SchoolClass clazz = schoolClassRepository.findByIdAndDeletedAtIsNull(dto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        schedule.setTeacher(teacher);
        schedule.setSubject(subject);
        schedule.setScheduleClass(clazz);
        
        Schedule saved = scheduleRepository.save(schedule);

        auditService.log("Schedule", saved.getId(), "CREATE", null, 
                        "Schedule for Class " + dto.getClassId() + " on " + dto.getDay());
        
        socketService.broadcast("schedule_created", scheduleMapper.toDto(saved));
        return scheduleMapper.toDto(saved);
    }

    @Transactional
    public ScheduleDTO update(Long id, ScheduleDTO dto) {
        Schedule schedule = scheduleRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
        
        validateSchedule(dto, id);

        String oldContent = schedule.toString();
        
        Teacher teacher = teacherRepository.findByIdAndDeletedAtIsNull(dto.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        Subject subject = subjectRepository.findByIdAndDeletedAtIsNull(dto.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        SchoolClass clazz = schoolClassRepository.findByIdAndDeletedAtIsNull(dto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        schedule.setDay(dto.getDay());
        schedule.setStartTime(dto.getStartTime());
        schedule.setEndTime(dto.getEndTime());
        schedule.setTeacher(teacher);
        schedule.setSubject(subject);
        schedule.setScheduleClass(clazz);

        Schedule updated = scheduleRepository.save(schedule);
        auditService.log("Schedule", updated.getId(), "UPDATE", oldContent, updated.toString());
        return scheduleMapper.toDto(updated);
    }

    @Transactional
    public void delete(Long id) {
        Schedule schedule = scheduleRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
        
        String oldContent = schedule.toString();
        schedule.setDeletedAt(LocalDateTime.now());
        scheduleRepository.save(schedule);
        auditService.log("Schedule", id, "DELETE", oldContent, "SOFT DELETE");
    }

    private void checkStudentScheduleConflict(Schedule schedule) {
        // Explicit check for student schedule conflict.
        // In this system, students are tied to a class, so class conflict is student conflict.
        checkTeacherScheduleConflict(schedule.getTeacher().getId(), schedule.getDay(), schedule.getStartTime(), schedule.getEndTime(), schedule.getId());
        checkClassScheduleConflict(schedule.getScheduleClass().getId(), schedule.getDay(), schedule.getStartTime(), schedule.getEndTime(), schedule.getId());
    }

    private void validateSchedule(ScheduleDTO dto, Long id) {
        checkTeacherScheduleConflict(dto.getTeacherId(), dto.getDay(), dto.getStartTime(), dto.getEndTime(), id);
        checkClassScheduleConflict(dto.getClassId(), dto.getDay(), dto.getStartTime(), dto.getEndTime(), id);
    }

    private void checkTeacherScheduleConflict(Long teacherId, String day, LocalTime startTime, LocalTime endTime, Long currentScheduleId) {
        var teacherConflicts = scheduleRepository.findConflictingTeacherSchedules(
                teacherId, day, startTime, endTime);
        if (teacherConflicts.stream().anyMatch(s -> !s.getId().equals(currentScheduleId))) {
            throw new RuntimeException("Teacher has a schedule conflict at this time");
        }
    }

    private void checkClassScheduleConflict(Long classId, String day, LocalTime startTime, LocalTime endTime, Long currentScheduleId) {
        var classConflicts = scheduleRepository.findConflictingClassSchedules(
                classId, day, startTime, endTime);
        if (classConflicts.stream().anyMatch(s -> !s.getId().equals(currentScheduleId))) {
            throw new RuntimeException("Class has a schedule conflict at this time");
        }
    }
}
