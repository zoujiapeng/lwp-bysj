package com.lwp.talksystem.controller;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.dto.ApiResponse;
import com.lwp.talksystem.enums.AppointmentStatus;
import com.lwp.talksystem.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentController {
    private final AppointmentService service;

    @GetMapping
    public ApiResponse<List<AppointmentView>> list(@RequestParam(required = false) AppointmentStatus status) {
        return ApiResponse.ok(service.list(status));
    }

    @PostMapping
    public ApiResponse<AppointmentView> create(@Valid @RequestBody AppointmentRequest request) {
        return ApiResponse.ok(service.create(request));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<AppointmentView> action(@PathVariable Long id,
                                               @Valid @RequestBody AppointmentActionRequest request) {
        return ApiResponse.ok(service.action(id, request));
    }
}
