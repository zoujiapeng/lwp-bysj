package com.lwp.talksystem.controller;

import com.lwp.talksystem.dto.ApiDtos.DashboardView;
import com.lwp.talksystem.dto.ApiResponse;
import com.lwp.talksystem.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService service;

    @GetMapping
    public ApiResponse<DashboardView> dashboard() {
        return ApiResponse.ok(service.dashboard());
    }
}
