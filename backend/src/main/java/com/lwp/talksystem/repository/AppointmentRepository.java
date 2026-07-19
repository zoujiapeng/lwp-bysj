package com.lwp.talksystem.repository;

import com.lwp.talksystem.entity.Appointment;
import com.lwp.talksystem.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<Appointment> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);
    List<Appointment> findAllByOrderByCreatedAtDesc();
    long countByStatus(AppointmentStatus status);
    long countByTeacherIdAndStatus(Long teacherId, AppointmentStatus status);
}
