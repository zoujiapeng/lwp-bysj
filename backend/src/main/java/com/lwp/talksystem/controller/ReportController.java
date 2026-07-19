package com.lwp.talksystem.controller;

import com.lwp.talksystem.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService service;

    @GetMapping("/talk/{id}.docx")
    public ResponseEntity<byte[]> talk(@PathVariable Long id) {
        return docx(service.single(id), "谈话记录-" + id + ".docx");
    }

    @GetMapping("/student/{studentId}.docx")
    public ResponseEntity<byte[]> student(@PathVariable Long studentId) {
        return docx(service.studentHistory(studentId), "学生谈话历史-" + studentId + ".docx");
    }

    private ResponseEntity<byte[]> docx(byte[] bytes, String filename) {
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(bytes);
    }
}
