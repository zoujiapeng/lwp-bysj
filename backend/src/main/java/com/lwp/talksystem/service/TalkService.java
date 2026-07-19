package com.lwp.talksystem.service;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.entity.*;
import com.lwp.talksystem.enums.*;
import com.lwp.talksystem.exception.BusinessException;
import com.lwp.talksystem.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class TalkService {
    private final TalkRecordRepository talkRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final AppointmentRepository appointmentRepository;
    private final NotificationService notificationService;

    public List<TalkView> list(Long studentId, String keyword, String type) {
        User current = SecurityUtils.currentUser();
        List<TalkRecord> items = switch (current.getRole()) {
            case STUDENT -> talkRepository.findByStudentIdOrderByStartTimeDesc(current.getId());
            case TEACHER -> studentId == null
                    ? talkRepository.findByTeacherIdOrderByStartTimeDesc(current.getId())
                    : talkRepository.findByTeacherIdOrderByStartTimeDesc(current.getId()).stream()
                        .filter(item -> item.getStudent().getId().equals(studentId)).toList();
            case ADMIN -> studentId == null
                    ? talkRepository.findAllByOrderByStartTimeDesc()
                    : talkRepository.findByStudentIdOrderByStartTimeDesc(studentId);
        };
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        return items.stream()
                .filter(item -> key.isBlank() || item.getTitle().toLowerCase().contains(key)
                        || item.getStudent().getRealName().toLowerCase().contains(key)
                        || item.getKeyPoints().toLowerCase().contains(key))
                .filter(item -> type == null || type.isBlank() || type.equals(item.getType()))
                .map(this::toView).toList();
    }

    public TalkView detail(Long id) {
        return toView(authorized(id));
    }

    @Transactional
    public TalkView create(TalkRequest request) {
        User current = SecurityUtils.currentUser();
        if (current.getRole() == Role.STUDENT) throw new BusinessException("学生不能创建正式谈话记录");
        User student = requireRole(request.studentId(), Role.STUDENT, "学生");
        User teacher = current.getRole() == Role.TEACHER ? current : requireRole(request.teacherId(), Role.TEACHER, "教师");
        TalkRecord item = new TalkRecord();
        apply(item, request, student, teacher);
        if (request.appointmentId() != null) {
            Appointment appointment = appointmentRepository.findById(request.appointmentId())
                    .orElseThrow(() -> new BusinessException("预约不存在"));
            validateAppointmentForTalk(appointment, student, teacher, true);
            item.setAppointment(appointment);
            appointment.setStatus(AppointmentStatus.COMPLETED);
            appointmentRepository.save(appointment);
        }
        item = talkRepository.save(item);
        notificationService.send(student, "新增谈话记录", "教师已完成“" + item.getTitle() + "”谈话记录");
        return toView(item);
    }

    @Transactional
    public TalkView update(Long id, TalkRequest request) {
        TalkRecord item = authorizedForWrite(id);
        User student = requireRole(request.studentId(), Role.STUDENT, "学生");
        User teacher = SecurityUtils.currentUser().getRole() == Role.TEACHER
                ? SecurityUtils.currentUser() : requireRole(request.teacherId(), Role.TEACHER, "教师");
        if (item.getAppointment() != null) {
            validateAppointmentForTalk(item.getAppointment(), student, teacher, false);
        }
        apply(item, request, student, teacher);
        return toView(talkRepository.save(item));
    }

    @Transactional
    public void delete(Long id) {
        TalkRecord item = authorizedForWrite(id);
        if (item.getStatus() == TalkStatus.ARCHIVED) throw new BusinessException("已归档记录不能删除");
        talkRepository.delete(item);
    }

    public List<TalkRecord> authorizedHistory(Long studentId) {
        profileRepository.findByUserId(studentId).orElseThrow(() -> new BusinessException("学生档案不存在"));
        User current = SecurityUtils.currentUser();
        if (current.getRole() == Role.STUDENT && !current.getId().equals(studentId)) {
            throw new BusinessException("只能查看本人记录");
        }
        return talkRepository.findByStudentIdOrderByStartTimeDesc(studentId).stream()
                .filter(item -> current.getRole() != Role.TEACHER || item.getTeacher().getId().equals(current.getId()))
                .toList();
    }

    public List<String> historyTexts(Long studentId) {
        return authorizedHistory(studentId).stream()
                .map(item -> item.getStartTime() + " " + item.getTitle() + "\n" + item.getMainContent()
                        + "\n建议：" + item.getTeacherAdvice() + "\n后续：" + item.getFollowUpPlan())
                .toList();
    }

    public TalkRecord authorized(Long id) {
        TalkRecord item = talkRepository.findById(id).orElseThrow(() -> new BusinessException("谈话记录不存在"));
        User current = SecurityUtils.currentUser();
        boolean allowed = current.getRole() == Role.ADMIN
                || (current.getRole() == Role.TEACHER && item.getTeacher().getId().equals(current.getId()))
                || (current.getRole() == Role.STUDENT && item.getStudent().getId().equals(current.getId()));
        if (!allowed) throw new BusinessException("无权查看该记录");
        return item;
    }

    private TalkRecord authorizedForWrite(Long id) {
        TalkRecord item = authorized(id);
        if (SecurityUtils.currentUser().getRole() == Role.STUDENT) throw new BusinessException("学生不能修改谈话记录");
        return item;
    }

    private void apply(TalkRecord item, TalkRequest request, User student, User teacher) {
        item.setStudent(student);
        item.setTeacher(teacher);
        item.setTitle(request.title().trim());
        item.setType(request.type().trim());
        item.setStartTime(request.startTime());
        item.setDurationMinutes(request.durationMinutes());
        item.setLocation(request.location());
        item.setKeyPoints(request.keyPoints().trim());
        item.setMainContent(request.mainContent().trim());
        item.setStudentResponse(request.studentResponse());
        item.setTeacherAdvice(request.teacherAdvice());
        item.setFollowUpPlan(request.followUpPlan());
        item.setPrivacyLevel(request.privacyLevel() == null ? PrivacyLevel.NORMAL : request.privacyLevel());
        item.setStatus(request.status() == null ? TalkStatus.DRAFT : request.status());
        item.setGeneratedByAi(request.generatedByAi());
    }

    private void validateAppointmentForTalk(Appointment appointment, User student, User teacher, boolean requireAccepted) {
        if (!appointment.getStudent().getId().equals(student.getId())) {
            throw new BusinessException("预约与学生不匹配");
        }
        if (appointment.getTeacher() == null || !appointment.getTeacher().getId().equals(teacher.getId())) {
            throw new BusinessException("预约与谈话教师不匹配");
        }
        if (requireAccepted && appointment.getStatus() != AppointmentStatus.ACCEPTED) {
            throw new BusinessException("只有已接受的预约才能登记谈话记录");
        }
    }

    private User requireRole(Long id, Role role, String label) {
        if (id == null) throw new BusinessException("请选择" + label);
        User user = userRepository.findById(id).orElseThrow(() -> new BusinessException(label + "不存在"));
        if (user.getRole() != role) throw new BusinessException("所选用户不是" + label);
        return user;
    }

    private TalkView toView(TalkRecord item) {
        String studentNo = profileRepository.findByUserId(item.getStudent().getId())
                .map(StudentProfile::getStudentNo).orElse("");
        return ViewMapper.talk(item, studentNo);
    }
}
