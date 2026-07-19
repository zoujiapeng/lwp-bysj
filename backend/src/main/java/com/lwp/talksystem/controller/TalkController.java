package com.lwp.talksystem.controller;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.dto.ApiResponse;
import com.lwp.talksystem.service.TalkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/talks")
@RequiredArgsConstructor
public class TalkController {
    private final TalkService service;

    @GetMapping
    public ApiResponse<List<TalkView>> list(@RequestParam(required = false) Long studentId,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String type) {
        return ApiResponse.ok(service.list(studentId, keyword, type));
    }

    @GetMapping("/{id}")
    public ApiResponse<TalkView> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<TalkView> create(@Valid @RequestBody TalkRequest request) {
        return ApiResponse.ok(service.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<TalkView> update(@PathVariable Long id, @Valid @RequestBody TalkRequest request) {
        return ApiResponse.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok();
    }
}
