package com.lwp.talksystem.repository;

import com.lwp.talksystem.entity.User;
import com.lwp.talksystem.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    List<User> findByRoleAndEnabledTrueOrderByRealName(Role role);
    long countByRole(Role role);
}
