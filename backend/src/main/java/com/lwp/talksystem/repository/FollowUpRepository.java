package com.lwp.talksystem.repository;

import com.lwp.talksystem.entity.FollowUp;
import com.lwp.talksystem.enums.FollowUpStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {
    List<FollowUp> findByTeacherIdOrderByDueDateAsc(Long teacherId);
    List<FollowUp> findAllByOrderByDueDateAsc();
    long countByStatus(FollowUpStatus status);
    long countByTeacherIdAndStatus(Long teacherId, FollowUpStatus status);
    List<FollowUp> findByStatusAndDueDateLessThanEqual(FollowUpStatus status, LocalDate dueDate);
}
