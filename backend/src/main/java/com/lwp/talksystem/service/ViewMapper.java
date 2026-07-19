package com.lwp.talksystem.service;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.entity.*;

import java.time.LocalDate;

public final class ViewMapper {
    private ViewMapper() {}

    public static UserView user(User user) {
        return new UserView(user.getId(), user.getUsername(), user.getRealName(), user.getRole(),
                user.getDepartment(), user.getPhone(), user.isEnabled(), user.getCreatedAt());
    }

    public static StudentView student(StudentProfile profile) {
        User user = profile.getUser();
        return new StudentView(profile.getId(), user.getId(), user.getUsername(), user.getRealName(),
                profile.getStudentNo(), profile.getCollege(), profile.getMajor(), profile.getClassName(),
                user.getPhone(), profile.getDormitory(), profile.getFamilyCondition(),
                profile.getFocusLevel(), profile.getNotes());
    }

    public static AppointmentView appointment(Appointment item) {
        User teacher = item.getTeacher();
        return new AppointmentView(item.getId(), item.getStudent().getId(), item.getStudent().getRealName(),
                teacher == null ? null : teacher.getId(), teacher == null ? null : teacher.getRealName(),
                item.getTopic(), item.getReason(), item.getPreferredStart(), item.getScheduledStart(),
                item.getLocation(), item.getUrgency(), item.getStatus(), item.getTeacherRemark(), item.getCreatedAt());
    }

    public static TalkView talk(TalkRecord item, String studentNo) {
        return new TalkView(item.getId(), item.getStudent().getId(), item.getStudent().getRealName(), studentNo,
                item.getTeacher().getId(), item.getTeacher().getRealName(),
                item.getAppointment() == null ? null : item.getAppointment().getId(),
                item.getTitle(), item.getType(), item.getStartTime(), item.getDurationMinutes(), item.getLocation(),
                item.getKeyPoints(), item.getMainContent(), item.getStudentResponse(), item.getTeacherAdvice(),
                item.getFollowUpPlan(), item.getPrivacyLevel(), item.getStatus(), item.isGeneratedByAi(),
                item.getCreatedAt(), item.getUpdatedAt());
    }

    public static FollowUpView followUp(FollowUp item) {
        TalkRecord talk = item.getTalkRecord();
        return new FollowUpView(item.getId(), talk.getId(), talk.getTitle(), talk.getStudent().getId(),
                talk.getStudent().getRealName(), item.getTeacher().getId(), item.getTeacher().getRealName(),
                item.getDueDate(), item.getMethod(), item.getContent(), item.getResult(), item.getStatus(),
                item.getCompletedAt(), item.getCreatedAt(),
                item.getStatus() == com.lwp.talksystem.enums.FollowUpStatus.PENDING
                        && item.getDueDate().isBefore(LocalDate.now()));
    }

    public static TemplateView template(TalkTemplate item) {
        return new TemplateView(item.getId(), item.getName(), item.getType(), item.getOutline(),
                item.isEnabled(), item.getCreatedAt());
    }

    public static NotificationView notification(Notification item) {
        return new NotificationView(item.getId(), item.getTitle(), item.getContent(),
                item.isReadFlag(), item.getCreatedAt());
    }
}
