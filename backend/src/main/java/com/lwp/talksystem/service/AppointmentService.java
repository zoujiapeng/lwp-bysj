package com.lwp.talksystem.service;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.entity.Appointment;
import com.lwp.talksystem.entity.User;
import com.lwp.talksystem.enums.*;
import com.lwp.talksystem.exception.BusinessException;
import com.lwp.talksystem.repository.AppointmentRepository;
import com.lwp.talksystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public List<AppointmentView> list(AppointmentStatus status) {
        User current = SecurityUtils.currentUser();
        List<Appointment> items = switch (current.getRole()) {
            case STUDENT -> appointmentRepository.findByStudentIdOrderByCreatedAtDesc(current.getId());
            case TEACHER -> appointmentRepository.findAllByOrderByCreatedAtDesc().stream()
                    .filter(item -> item.getTeacher() == null || item.getTeacher().getId().equals(current.getId()))
                    .toList();
            case ADMIN -> appointmentRepository.findAllByOrderByCreatedAtDesc();
        };
        return items.stream().filter(item -> status == null || item.getStatus() == status)
                .map(ViewMapper::appointment).toList();
    }

    @Transactional
    public AppointmentView create(AppointmentRequest request) {
        User current = SecurityUtils.currentUser();
        User student = current.getRole() == Role.STUDENT ? current : requireRole(request.studentId(), Role.STUDENT, "学生");
        User teacher = request.teacherId() == null ? null : requireRole(request.teacherId(), Role.TEACHER, "教师");
        Appointment item = new Appointment();
        item.setStudent(student);
        item.setTeacher(teacher);
        item.setTopic(request.topic().trim());
        item.setReason(request.reason().trim());
        item.setPreferredStart(request.preferredStart());
        item.setLocation(request.location());
        item.setUrgency(request.urgency() == null ? Urgency.NORMAL : request.urgency());
        item = appointmentRepository.save(item);
        if (teacher != null) {
            notificationService.send(teacher, "收到新的谈话预约", student.getRealName() + "提交了“" + item.getTopic() + "”预约");
        }
        return ViewMapper.appointment(item);
    }

    @Transactional
    public AppointmentView action(Long id, AppointmentActionRequest request) {
        Appointment item = appointmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约不存在"));
        User current = SecurityUtils.currentUser();
        if (current.getRole() == Role.STUDENT) {
            if (!item.getStudent().getId().equals(current.getId()) || request.status() != AppointmentStatus.CANCELLED) {
                throw new BusinessException("学生只能取消自己的预约");
            }
        } else {
            if (current.getRole() == Role.TEACHER && item.getTeacher() != null
                    && !item.getTeacher().getId().equals(current.getId())) {
                throw new BusinessException("该预约不属于当前教师");
            }
            if (current.getRole() == Role.TEACHER && item.getTeacher() == null
                    && (request.status() == AppointmentStatus.ACCEPTED || request.status() == AppointmentStatus.REJECTED)) {
                item.setTeacher(current);
            }
            if (request.status() == AppointmentStatus.ACCEPTED) {
                if (current.getRole() == Role.ADMIN && request.teacherId() != null) {
                    item.setTeacher(requireRole(request.teacherId(), Role.TEACHER, "教师"));
                }
                if (item.getTeacher() == null) throw new BusinessException("接受预约前请选择负责教师");
                if (request.scheduledStart() == null && item.getScheduledStart() == null) {
                    throw new BusinessException("接受预约时必须安排谈话时间");
                }
            }
        }
        validateTransition(item.getStatus(), request.status());
        item.setStatus(request.status());
        if (request.scheduledStart() != null) item.setScheduledStart(request.scheduledStart());
        if (request.location() != null) item.setLocation(request.location());
        if (request.teacherRemark() != null) item.setTeacherRemark(request.teacherRemark());
        appointmentRepository.save(item);
        notificationService.send(item.getStudent(), "预约状态已更新",
                "“" + item.getTopic() + "”当前状态：" + request.status().name());
        return ViewMapper.appointment(item);
    }

    public Appointment get(Long id) {
        return appointmentRepository.findById(id).orElseThrow(() -> new BusinessException("预约不存在"));
    }

    private User requireRole(Long id, Role role, String label) {
        if (id == null) throw new BusinessException("请选择" + label);
        User user = userRepository.findById(id).orElseThrow(() -> new BusinessException(label + "不存在"));
        if (user.getRole() != role) throw new BusinessException("所选用户不是" + label);
        return user;
    }

    private void validateTransition(AppointmentStatus from, AppointmentStatus to) {
        boolean allowed = switch (from) {
            case PENDING -> to == AppointmentStatus.ACCEPTED || to == AppointmentStatus.REJECTED
                    || to == AppointmentStatus.CANCELLED;
            case ACCEPTED -> to == AppointmentStatus.ACCEPTED || to == AppointmentStatus.COMPLETED
                    || to == AppointmentStatus.CANCELLED;
            case REJECTED, COMPLETED, CANCELLED -> false;
        };
        if (!allowed) throw new BusinessException("不允许从 " + from + " 变更为 " + to);
    }
}
