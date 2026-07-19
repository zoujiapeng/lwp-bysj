package com.lwp.talksystem.service;

import com.lwp.talksystem.entity.FollowUp;
import com.lwp.talksystem.enums.FollowUpStatus;
import com.lwp.talksystem.repository.FollowUpRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class ReminderScheduler {
    private final FollowUpRepository repository;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 8 * * *", zone = "Asia/Shanghai")
    public void remindDueFollowUps() {
        LocalDate today = LocalDate.now();
        for (FollowUp item : repository.findByStatusAndDueDateLessThanEqual(FollowUpStatus.PENDING, today)) {
            notificationService.send(item.getTeacher(), "回访任务到期提醒",
                    item.getTalkRecord().getStudent().getRealName() + "：" + item.getContent() + "，计划日期 " + item.getDueDate());
        }
    }
}
