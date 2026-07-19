package com.lwp.talksystem.service;

import com.lwp.talksystem.dto.ApiDtos.NotificationView;
import com.lwp.talksystem.entity.Notification;
import com.lwp.talksystem.entity.User;
import com.lwp.talksystem.exception.BusinessException;
import com.lwp.talksystem.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository repository;

    @Transactional
    public void send(User user, String title, String content) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setContent(content);
        repository.save(notification);
    }

    public List<NotificationView> mine() {
        Long userId = SecurityUtils.currentUser().getId();
        return repository.findTop50ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(ViewMapper::notification).toList();
    }

    public long unreadCount() {
        return repository.countByUserIdAndReadFlagFalse(SecurityUtils.currentUser().getId());
    }

    @Transactional
    public void read(Long id) {
        Notification notification = repository.findById(id)
                .orElseThrow(() -> new BusinessException("通知不存在"));
        if (!notification.getUser().getId().equals(SecurityUtils.currentUser().getId())) {
            throw new BusinessException("不能操作他人通知");
        }
        notification.setReadFlag(true);
        repository.save(notification);
    }

    @Transactional
    public void readAll() {
        repository.findTop50ByUserIdOrderByCreatedAtDesc(SecurityUtils.currentUser().getId()).forEach(item -> {
            item.setReadFlag(true);
            repository.save(item);
        });
    }
}
