package com.lwp.talksystem.controller;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.dto.ApiResponse;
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
    public ApiResponse<AiTextResponse> draft(@Valid @RequestBody DraftRequest request) {
        return ApiResponse.ok(aiService.generate(request));
    }

    @PostMapping("/polish")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<AiTextResponse> polish(@Valid @RequestBody PolishRequest request) {
        return ApiResponse.ok(aiService.polish(request));
    }

    @GetMapping("/summary/{studentId}")
    public ApiResponse<AiTextResponse> summary(@PathVariable Long studentId) {
        String name = userService.get(studentId).getRealName();
        return ApiResponse.ok(aiService.summarize(name, talkService.historyTexts(studentId)));
    }
}
