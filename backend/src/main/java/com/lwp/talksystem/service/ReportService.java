package com.lwp.talksystem.service;

import com.lwp.talksystem.entity.StudentProfile;
import com.lwp.talksystem.entity.TalkRecord;
import com.lwp.talksystem.exception.BusinessException;
import com.lwp.talksystem.repository.StudentProfileRepository;
import com.lwp.talksystem.repository.TalkRecordRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final TalkService talkService;
    private final TalkRecordRepository talkRepository;
    private final StudentProfileRepository profileRepository;
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public byte[] single(Long id) {
        TalkRecord talk = talkService.authorized(id);
        try (XWPFDocument document = new XWPFDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            title(document, "师生谈心谈话记录");
            field(document, "学生", talk.getStudent().getRealName());
            field(document, "教师", talk.getTeacher().getRealName());
            field(document, "时间", talk.getStartTime().format(DATE_TIME));
            field(document, "地点", value(talk.getLocation()));
            field(document, "类型", talk.getType());
            field(document, "时长", talk.getDurationMinutes() + " 分钟");
            section(document, "谈话要点", talk.getKeyPoints());
            section(document, "主要谈话内容", talk.getMainContent());
            section(document, "学生反馈", talk.getStudentResponse());
            section(document, "教师建议", talk.getTeacherAdvice());
            section(document, "后续安排", talk.getFollowUpPlan());
            footer(document);
            document.write(output);
            return output.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("Word 导出失败：" + e.getMessage());
        }
    }

    public byte[] studentHistory(Long studentId) {
        talkService.historyTexts(studentId);
        StudentProfile profile = profileRepository.findByUserId(studentId)
                .orElseThrow(() -> new BusinessException("学生档案不存在"));
        List<TalkRecord> records = talkRepository.findByStudentIdOrderByStartTimeDesc(studentId);
        try (XWPFDocument document = new XWPFDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            title(document, profile.getUser().getRealName() + "谈心谈话历史记录");
            field(document, "学号", profile.getStudentNo());
            field(document, "班级", value(profile.getClassName()));
            field(document, "学院", value(profile.getCollege()));
            field(document, "记录数量", String.valueOf(records.size()));
            int index = 1;
            for (TalkRecord talk : records) {
                XWPFParagraph heading = document.createParagraph();
                heading.setPageBreak(index > 1);
                XWPFRun run = heading.createRun();
                run.setBold(true);
                run.setFontSize(14);
                run.setText(index++ + ". " + talk.getTitle() + "（" + talk.getStartTime().format(DATE_TIME) + "）");
                field(document, "教师", talk.getTeacher().getRealName());
                field(document, "类型", talk.getType());
                section(document, "主要内容", talk.getMainContent());
                section(document, "学生反馈", talk.getStudentResponse());
                section(document, "教师建议", talk.getTeacherAdvice());
                section(document, "后续安排", talk.getFollowUpPlan());
            }
            footer(document);
            document.write(output);
            return output.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("Word 导出失败：" + e.getMessage());
        }
    }

    private void title(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun run = paragraph.createRun();
        run.setBold(true);
        run.setFontSize(18);
        run.setText(text);
    }

    private void field(XWPFDocument document, String label, String value) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun labelRun = paragraph.createRun();
        labelRun.setBold(true);
        labelRun.setText(label + "：");
        paragraph.createRun().setText(value(value));
    }

    private void section(XWPFDocument document, String label, String value) {
        XWPFParagraph heading = document.createParagraph();
        XWPFRun run = heading.createRun();
        run.setBold(true);
        run.setText(label);
        XWPFParagraph body = document.createParagraph();
        body.setIndentationFirstLine(400);
        body.createRun().setText(value(value));
    }

    private void footer(XWPFDocument document) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.RIGHT);
        paragraph.createRun().setText("本材料由师生谈心谈话记录生成系统导出");
    }

    private String value(String value) {
        return value == null || value.isBlank() ? "未填写" : value;
    }
}
