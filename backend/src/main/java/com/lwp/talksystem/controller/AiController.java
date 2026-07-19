package com.lwp.talksystem.controller;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.dto.ApiResponse;
import com.lwp.talksystem.entity.User;
import com.lwp.talksystem.enums.Role;
import com.lwp.talksystem.exception.BusinessException;
import com.lwp.talksystem.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {
    private final AiDraftService aiService;
    private final TalkService talkService;
    private final UserService userService;

    @PostMapping("/draft")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<DraftResult> draft(@Valid @RequestBody DraftRequest request) {
        User student = requireStudent(request.studentId());
        DraftRequest normalized = new DraftRequest(student.getId(), student.getRealName(), request.type(),
                request.keyPoints(), request.studentResponse(), request.expectedDirection());
        return ApiResponse.ok(aiService.generate(normalized));
    }

    @PostMapping("/polish")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<AiTextResponse> polish(@Valid @RequestBody PolishRequest request) {
        return ApiResponse.ok(aiService.polish(request));
    }

    @GetMapping("/summary/{studentId}")
    public ApiResponse<AiTextResponse> summary(@PathVariable Long studentId) {
        User student = requireStudent(studentId);
        return ApiResponse.ok(aiService.summarize(student.getRealName(), talkService.historyTexts(studentId)));
    }

    private User requireStudent(Long id) {
        User user = userService.get(id);
        if (user.getRole() != Role.STUDENT) throw new BusinessException("所选用户不是学生");
        return user;
    }
}
