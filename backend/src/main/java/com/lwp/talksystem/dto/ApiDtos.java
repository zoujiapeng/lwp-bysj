package com.lwp.talksystem.dto;

import com.lwp.talksystem.enums.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class ApiDtos {
    private ApiDtos() {}

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record LoginResponse(String token, UserView user) {}
    public record ChangePasswordRequest(@NotBlank String oldPassword, @NotBlank @Size(min = 6) String newPassword) {}

    public record UserView(Long id, String username, String realName, Role role, String department,
                           String phone, boolean enabled, LocalDateTime createdAt) {}

    public record UserCreateRequest(@NotBlank String username, @NotBlank @Size(min = 6) String password,
                                    @NotBlank String realName, @NotNull Role role,
                                    String department, String phone) {}

    public record UserUpdateRequest(String realName, String department, String phone,
                                    Boolean enabled, @Size(min = 6) String newPassword) {}

    public record StudentRequest(@NotBlank String username, @NotBlank @Size(min = 6) String password,
                                 @NotBlank String realName, @NotBlank String studentNo,
                                 String college, String major, String className, String phone,
                                 String dormitory, String familyCondition, String focusLevel, String notes) {}

    public record StudentUpdateRequest(String realName, String college, String major, String className,
                                       String phone, String dormitory, String familyCondition,
                                       String focusLevel, String notes) {}

    public record StudentView(Long profileId, Long userId, String username, String realName,
                              String studentNo, String college, String major, String className,
                              String phone, String dormitory, String familyCondition,
                              String focusLevel, String notes) {}

    public record AppointmentRequest(Long studentId, Long teacherId, @NotBlank String topic,
                                     @NotBlank String reason, LocalDateTime preferredStart,
                                     String location, Urgency urgency) {}

    public record AppointmentActionRequest(@NotNull AppointmentStatus status, Long teacherId,
                                           LocalDateTime scheduledStart, String location,
                                           String teacherRemark) {}

    public record AppointmentView(Long id, Long studentId, String studentName, Long teacherId,
                                  String teacherName, String topic, String reason,
                                  LocalDateTime preferredStart, LocalDateTime scheduledStart,
                                  String location, Urgency urgency, AppointmentStatus status,
                                  String teacherRemark, LocalDateTime createdAt) {}

    public record TalkRequest(Long studentId, Long teacherId, Long appointmentId,
                              @NotBlank String title, @NotBlank String type,
                              @NotNull LocalDateTime startTime,
                              @NotNull @Min(1) @Max(600) Integer durationMinutes,
                              String location, @NotBlank String keyPoints,
                              @NotBlank String mainContent, String studentResponse,
                              String teacherAdvice, String followUpPlan,
                              PrivacyLevel privacyLevel, TalkStatus status,
                              boolean generatedByAi) {}

    public record TalkView(Long id, Long studentId, String studentName, String studentNo,
                           Long teacherId, String teacherName, Long appointmentId,
                           String title, String type, LocalDateTime startTime,
                           Integer durationMinutes, String location, String keyPoints,
                           String mainContent, String studentResponse, String teacherAdvice,
                           String followUpPlan, PrivacyLevel privacyLevel, TalkStatus status,
                           boolean generatedByAi, LocalDateTime createdAt, LocalDateTime updatedAt) {}

    public record DraftRequest(@NotNull Long studentId, String studentName, @NotBlank String type,
                               @NotBlank String keyPoints, String studentResponse, String expectedDirection) {}
    public record DraftResult(String mainContent, String studentResponse, String teacherAdvice,
                              String followUpPlan, boolean externalAiUsed) {}
    public record PolishRequest(@NotBlank String text) {}
    public record AiTextResponse(String text, boolean externalAiUsed) {}

    public record FollowUpRequest(@NotNull Long talkRecordId, @NotNull LocalDate dueDate,
                                  @NotBlank String method, @NotBlank String content) {}
    public record FollowUpCompleteRequest(@NotBlank String result, FollowUpStatus status) {}
    public record FollowUpView(Long id, Long talkRecordId, String talkTitle, Long studentId,
                               String studentName, Long teacherId, String teacherName,
                               LocalDate dueDate, String method, String content, String result,
                               FollowUpStatus status, LocalDateTime completedAt,
                               LocalDateTime createdAt, boolean overdue) {}

    public record TemplateRequest(@NotBlank String name, @NotBlank String type,
                                  @NotBlank String outline, Boolean enabled) {}
    public record TemplateView(Long id, String name, String type, String outline,
                               boolean enabled, LocalDateTime createdAt) {}

    public record NotificationView(Long id, String title, String content,
                                   boolean readFlag, LocalDateTime createdAt) {}

    public record DashboardView(Map<String, Long> metrics,
                                List<AppointmentView> recentAppointments,
                                List<FollowUpView> dueFollowUps) {}

    public record ImportResult(int success, int failed, List<String> errors) {}
}
