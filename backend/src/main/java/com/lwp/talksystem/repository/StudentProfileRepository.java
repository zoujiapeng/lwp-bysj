package com.lwp.talksystem.repository;

import com.lwp.talksystem.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    Optional<StudentProfile> findByUserId(Long userId);
    Optional<StudentProfile> findByStudentNo(String studentNo);
    boolean existsByStudentNo(String studentNo);
}
