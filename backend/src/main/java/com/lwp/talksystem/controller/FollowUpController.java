package com.lwp.talksystem.controller;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.dto.ApiResponse;
import com.lwp.talksystem.enums.FollowUpStatus;
import com.lwp.talksystem.service.FollowUpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/follow-ups")
@RequiredArgsConstructor
public class FollowUpController {
    private final FollowUpService service;

    @GetMapping
    public ApiResponse<List<FollowUpView>> list(@RequestParam(required = false) FollowUpStatus status) {
        return ApiResponse.ok(service.list(status));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<FollowUpView> create(@Valid @RequestBody FollowUpRequest request) {
        return ApiResponse.ok(service.create(request));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<FollowUpView> complete(@PathVariable Long id,
                                              @Valid @RequestBody FollowUpCompleteRequest request) {
        return ApiResponse.ok(service.complete(id, request));
    }
}
