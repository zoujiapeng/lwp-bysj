package com.lwp.talksystem.controller;

import com.lwp.talksystem.dto.ApiDtos.NotificationView;
import com.lwp.talksystem.dto.ApiResponse;
import com.lwp.talksystem.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService service;

    @GetMapping
    public ApiResponse<List<NotificationView>> mine() {
        return ApiResponse.ok(service.mine());
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unreadCount() {
        return ApiResponse.ok(Map.of("count", service.unreadCount()));
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> read(@PathVariable Long id) {
        service.read(id);
        return ApiResponse.ok();
    }

    @PutMapping("/read-all")
    public ApiResponse<Void> readAll() {
        service.readAll();
        return ApiResponse.ok();
    }
}
