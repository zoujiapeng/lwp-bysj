package com.lwp.talksystem.service;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.entity.User;
import com.lwp.talksystem.enums.*;
import com.lwp.talksystem.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DashboardService {
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final TalkRecordRepository talkRepository;
    private final FollowUpRepository followUpRepository;

    public DashboardView dashboard() {
        User current = SecurityUtils.currentUser();
        LocalDate now = LocalDate.now();
        LocalDateTime monthStart = now.withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = now.plusMonths(1).withDayOfMonth(1).atStartOfDay();
        Map<String, Long> metrics = new LinkedHashMap<>();
        if (current.getRole() == Role.ADMIN) {
            metrics.put("students", userRepository.countByRole(Role.STUDENT));
            metrics.put("teachers", userRepository.countByRole(Role.TEACHER));
            metrics.put("pendingAppointments", appointmentRepository.countByStatus(AppointmentStatus.PENDING));
            metrics.put("monthlyTalks", talkRepository.countByStartTimeBetween(monthStart, monthEnd));
            metrics.put("pendingFollowUps", followUpRepository.countByStatus(FollowUpStatus.PENDING));
        } else if (current.getRole() == Role.TEACHER) {
            metrics.put("pendingAppointments", appointmentRepository.countByTeacherIdAndStatus(current.getId(), AppointmentStatus.PENDING));
            metrics.put("monthlyTalks", talkRepository.countByTeacherIdAndStartTimeBetween(current.getId(), monthStart, monthEnd));
            metrics.put("pendingFollowUps", followUpRepository.countByTeacherIdAndStatus(current.getId(), FollowUpStatus.PENDING));
        } else {
            metrics.put("appointments", (long) appointmentRepository.findByStudentIdOrderByCreatedAtDesc(current.getId()).size());
            metrics.put("talks", (long) talkRepository.findByStudentIdOrderByStartTimeDesc(current.getId()).size());
            metrics.put("pendingFollowUps", followUpRepository.findAllByOrderByDueDateAsc().stream()
                    .filter(f -> f.getTalkRecord().getStudent().getId().equals(current.getId()) && f.getStatus() == FollowUpStatus.PENDING).count());
        }

        List<AppointmentView> recentAppointments = (switch (current.getRole()) {
            case ADMIN -> appointmentRepository.findAllByOrderByCreatedAtDesc();
            case TEACHER -> appointmentRepository.findByTeacherIdOrderByCreatedAtDesc(current.getId());
            case STUDENT -> appointmentRepository.findByStudentIdOrderByCreatedAtDesc(current.getId());
        }).stream().limit(5).map(ViewMapper::appointment).toList();

        List<FollowUpView> due = (current.getRole() == Role.ADMIN
                ? followUpRepository.findAllByOrderByDueDateAsc()
                : current.getRole() == Role.TEACHER
                    ? followUpRepository.findByTeacherIdOrderByDueDateAsc(current.getId())
                    : followUpRepository.findAllByOrderByDueDateAsc().stream()
                        .filter(item -> item.getTalkRecord().getStudent().getId().equals(current.getId())).toList())
                .stream().filter(item -> item.getStatus() == FollowUpStatus.PENDING
                        && !item.getDueDate().isAfter(now.plusDays(7)))
                .limit(8).map(ViewMapper::followUp).toList();

        return new DashboardView(metrics, recentAppointments, due);
    }
}
