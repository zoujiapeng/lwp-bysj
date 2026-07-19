package com.lwp.talksystem.repository;

import com.lwp.talksystem.entity.TalkRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TalkRecordRepository extends JpaRepository<TalkRecord, Long> {
    List<TalkRecord> findByStudentIdOrderByStartTimeDesc(Long studentId);
    List<TalkRecord> findByTeacherIdOrderByStartTimeDesc(Long teacherId);
    List<TalkRecord> findAllByOrderByStartTimeDesc();
    long countByStartTimeBetween(LocalDateTime start, LocalDateTime end);
    long countByTeacherIdAndStartTimeBetween(Long teacherId, LocalDateTime start, LocalDateTime end);
}
