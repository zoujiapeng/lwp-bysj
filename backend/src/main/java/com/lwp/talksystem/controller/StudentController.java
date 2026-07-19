package com.lwp.talksystem.controller;

import com.lwp.talksystem.dto.ApiDtos.*;
import com.lwp.talksystem.dto.ApiResponse;
import com.lwp.talksystem.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import java.nio.charset.StandardCharsets;

import java.util.List;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService service;

    @GetMapping
    public ApiResponse<List<StudentView>> list(@RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) String className,
                                               @RequestParam(required = false) String focusLevel) {
        return ApiResponse.ok(service.list(keyword, className, focusLevel));
    }

    @GetMapping("/{userId}")
    public ApiResponse<StudentView> detail(@PathVariable Long userId) {
        return ApiResponse.ok(service.detail(userId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<StudentView> create(@Valid @RequestBody StudentRequest request) {
        return ApiResponse.ok(service.create(request));
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<StudentView> update(@PathVariable Long userId,
                                           @Valid @RequestBody StudentUpdateRequest request) {
        return ApiResponse.ok(service.update(userId, request));
    }

    @GetMapping("/import-template.xlsx")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> importTemplate() {
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("学生导入模板.xlsx", StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(service.importTemplate());
    }

    @PostMapping("/import-excel")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ImportResult> importExcel(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("导入完成", service.importExcel(file));
    }
}
