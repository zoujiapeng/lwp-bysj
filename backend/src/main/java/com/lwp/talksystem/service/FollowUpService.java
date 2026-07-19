package com.lwp.talksystem.service;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.entity.*;
import com.lwp.talksystem.enums.*;
import com.lwp.talksystem.exception.BusinessException;
import com.lwp.talksystem.repository.FollowUpRepository;
import com.lwp.talksystem.repository.TalkRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FollowUpService {
    private final FollowUpRepository repository;
    private final TalkRecordRepository talkRepository;
    private final NotificationService notificationService;

    public List<FollowUpView> list(FollowUpStatus status) {
        User current = SecurityUtils.currentUser();
        List<FollowUp> items = current.getRole() == Role.ADMIN
                ? repository.findAllByOrderByDueDateAsc()
                : current.getRole() == Role.TEACHER
                    ? repository.findByTeacherIdOrderByDueDateAsc(current.getId())
                    : repository.findAllByOrderByDueDateAsc().stream()
                        .filter(item -> item.getTalkRecord().getStudent().getId().equals(current.getId())).toList();
        return items.stream().filter(item -> status == null || item.getStatus() == status)
                .map(ViewMapper::followUp).toList();
    }

    @Transactional
    public FollowUpView create(FollowUpRequest request) {
        User current = SecurityUtils.currentUser();
        if (current.getRole() == Role.STUDENT) throw new BusinessException("学生不能创建回访任务");
        TalkRecord talk = talkRepository.findById(request.talkRecordId())
                .orElseThrow(() -> new BusinessException("谈话记录不存在"));
        if (current.getRole() == Role.TEACHER && !talk.getTeacher().getId().equals(current.getId())) {
            throw new BusinessException("只能为自己的谈话记录创建回访");
        }
        FollowUp item = new FollowUp();
        item.setTalkRecord(talk);
        item.setTeacher(talk.getTeacher());
        item.setDueDate(request.dueDate());
        item.setMethod(request.method());
        item.setContent(request.content());
        item = repository.save(item);
        notificationService.send(talk.getStudent(), "已安排后续回访", "预计于 " + item.getDueDate() + " 进行：" + item.getContent());
        return ViewMapper.followUp(item);
    }

    @Transactional
    public FollowUpView complete(Long id, FollowUpCompleteRequest request) {
        FollowUp item = authorized(id);
        if (SecurityUtils.currentUser().getRole() == Role.STUDENT) throw new BusinessException("学生不能完成回访任务");
        FollowUpStatus status = request.status() == null ? FollowUpStatus.COMPLETED : request.status();
        item.setResult(request.result());
        item.setStatus(status);
        if (status == FollowUpStatus.COMPLETED) item.setCompletedAt(LocalDateTime.now());
        item = repository.save(item);
        notificationService.send(item.getTalkRecord().getStudent(), "回访记录已更新", request.result());
        return ViewMapper.followUp(item);
    }

    public FollowUp authorized(Long id) {
        FollowUp item = repository.findById(id).orElseThrow(() -> new BusinessException("回访任务不存在"));
        User current = SecurityUtils.currentUser();
        boolean allowed = current.getRole() == Role.ADMIN
                || item.getTeacher().getId().equals(current.getId())
                || item.getTalkRecord().getStudent().getId().equals(current.getId());
        if (!allowed) throw new BusinessException("无权查看该回访");
        return item;
    }
}
