package com.lwp.talksystem.service;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.entity.User;
import com.lwp.talksystem.enums.Role;
import com.lwp.talksystem.exception.BusinessException;
import com.lwp.talksystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserView> list(Role role, String keyword) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        return userRepository.findAll().stream()
                .filter(user -> role == null || user.getRole() == role)
                .filter(user -> key.isBlank() || user.getUsername().toLowerCase().contains(key)
                        || user.getRealName().toLowerCase().contains(key))
                .map(ViewMapper::user)
                .toList();
    }

    public List<UserView> teachers() {
        return userRepository.findByRoleAndEnabledTrueOrderByRealName(Role.TEACHER).stream()
                .map(ViewMapper::user).toList();
    }

    @Transactional
    public UserView create(UserCreateRequest request) {
        if (request.role() == Role.STUDENT) {
            throw new BusinessException("学生账号请在学生档案中创建");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.username().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRealName(request.realName().trim());
        user.setRole(request.role());
        user.setDepartment(request.department());
        user.setPhone(request.phone());
        return ViewMapper.user(userRepository.save(user));
    }

    @Transactional
    public UserView update(Long id, UserUpdateRequest request) {
        User user = get(id);
        if (request.realName() != null && !request.realName().isBlank()) user.setRealName(request.realName().trim());
        if (request.department() != null) user.setDepartment(request.department());
        if (request.phone() != null) user.setPhone(request.phone());
        if (request.enabled() != null) user.setEnabled(request.enabled());
        if (request.newPassword() != null && !request.newPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.newPassword()));
        }
        return ViewMapper.user(userRepository.save(user));
    }

    public User get(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new BusinessException("用户不存在"));
    }
}
