package com.lwp.talksystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "student_profile", indexes = {
        @Index(name = "idx_student_no", columnList = "student_no"),
        @Index(name = "idx_student_class", columnList = "class_name")
})
@Getter
@Setter
@NoArgsConstructor
public class StudentProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "student_no", nullable = false, unique = true, length = 30)
    private String studentNo;

    @Column(length = 100)
    private String college;

    @Column(length = 100)
    private String major;

    @Column(name = "class_name", length = 100)
    private String className;

    @Column(length = 50)
    private String dormitory;

    @Column(length = 500)
    private String familyCondition;

    @Column(length = 20)
    private String focusLevel = "NORMAL";

    @Column(length = 1000)
    private String notes;
}
