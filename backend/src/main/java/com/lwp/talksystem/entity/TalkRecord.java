package com.lwp.talksystem.entity;

import com.lwp.talksystem.enums.PrivacyLevel;
import com.lwp.talksystem.enums.TalkStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "talk_record", indexes = {
        @Index(name = "idx_talk_student", columnList = "student_id"),
        @Index(name = "idx_talk_teacher", columnList = "teacher_id"),
        @Index(name = "idx_talk_start", columnList = "start_time")
})
@Getter
@Setter
@NoArgsConstructor
public class TalkRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private User teacher;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", unique = true)
    private Appointment appointment;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private Integer durationMinutes;

    @Column(length = 100)
    private String location;

    @Lob
    @Column(nullable = false)
    private String keyPoints;

    @Lob
    @Column(nullable = false)
    private String mainContent;

    @Lob
    private String studentResponse;

    @Lob
    private String teacherAdvice;

    @Lob
    private String followUpPlan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PrivacyLevel privacyLevel = PrivacyLevel.NORMAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TalkStatus status = TalkStatus.DRAFT;

    @Column(nullable = false)
    private boolean generatedByAi;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
