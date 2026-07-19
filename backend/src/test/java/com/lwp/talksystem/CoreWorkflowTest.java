package com.lwp.talksystem;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class CoreWorkflowTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void appointmentTalkAndFollowUpFormAClosedLoop() throws Exception {
        Session student = login("student", "student123");
        Session teacher = login("teacher", "teacher123");

        Map<String, Object> draftRequest = new LinkedHashMap<>();
        draftRequest.put("studentId", student.userId());
        draftRequest.put("studentName", "李同学");
        draftRequest.put("type", "学习");
        draftRequest.put("keyPoints", "课程安排、复习计划、阶段目标");
        draftRequest.put("studentResponse", "愿意按周执行计划");
        draftRequest.put("expectedDirection", "两周后回访");
        mockMvc.perform(post("/ai/draft")
                        .header("Authorization", bearer(teacher.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(draftRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.mainContent").isNotEmpty())
                .andExpect(jsonPath("$.data.teacherAdvice").isNotEmpty())
                .andExpect(jsonPath("$.data.followUpPlan").isNotEmpty())
                .andExpect(jsonPath("$.data.externalAiUsed").value(false));

        Map<String, Object> appointment = new LinkedHashMap<>();
        appointment.put("teacherId", teacher.userId());
        appointment.put("topic", "学业规划沟通");
        appointment.put("reason", "希望梳理本学期学习安排");
        appointment.put("preferredStart", LocalDateTime.now().plusDays(1).withSecond(0).withNano(0).toString());
        appointment.put("location", "辅导员办公室");
        appointment.put("urgency", "NORMAL");
        long appointmentId = postAndReadId("/appointments", appointment, student.token());

        Map<String, Object> accept = new LinkedHashMap<>();
        accept.put("status", "ACCEPTED");
        accept.put("scheduledStart", LocalDateTime.now().plusDays(1).withSecond(0).withNano(0).toString());
        accept.put("location", "辅导员办公室");
        mockMvc.perform(put("/appointments/{id}/status", appointmentId)
                        .header("Authorization", bearer(teacher.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(accept)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"));

        Map<String, Object> talk = new LinkedHashMap<>();
        talk.put("studentId", student.userId());
        talk.put("appointmentId", appointmentId);
        talk.put("title", "学业规划谈话记录");
        talk.put("type", "学习");
        talk.put("startTime", LocalDateTime.now().withSecond(0).withNano(0).toString());
        talk.put("durationMinutes", 30);
        talk.put("location", "辅导员办公室");
        talk.put("keyPoints", "课程安排、复习计划、阶段目标");
        talk.put("mainContent", "围绕本学期课程安排和复习计划进行了沟通，并明确了阶段目标。");
        talk.put("studentResponse", "学生认可计划并愿意执行。");
        talk.put("teacherAdvice", "按周拆分任务并记录完成情况。");
        talk.put("followUpPlan", "两周后检查计划执行情况。");
        talk.put("privacyLevel", "NORMAL");
        talk.put("status", "ARCHIVED");
        talk.put("generatedByAi", false);
        long talkId = postAndReadId("/talks", talk, teacher.token());

        byte[] report = mockMvc.perform(get("/reports/talk/{id}.docx", talkId)
                        .header("Authorization", bearer(teacher.token())))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        assertTrue(report.length > 1000, "Word 导出内容不应为空");

        Map<String, Object> followUp = new LinkedHashMap<>();
        followUp.put("talkRecordId", talkId);
        followUp.put("dueDate", LocalDate.now().plusDays(14).toString());
        followUp.put("method", "面谈");
        followUp.put("content", "检查学习计划执行情况");
        long followUpId = postAndReadId("/follow-ups", followUp, teacher.token());

        String talkBody = mockMvc.perform(get("/talks/{id}", talkId)
                        .header("Authorization", bearer(student.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ARCHIVED"))
                .andReturn().getResponse().getContentAsString();
        assertTrue(objectMapper.readTree(talkBody).path("data").path("id").asLong() > 0);

        String followUpBody = mockMvc.perform(get("/follow-ups")
                        .header("Authorization", bearer(student.token())))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        boolean found = false;
        for (JsonNode item : objectMapper.readTree(followUpBody).path("data")) {
            if (item.path("id").asLong() == followUpId) found = true;
        }
        assertTrue(found, "学生应能看到与本人谈话关联的回访任务");
    }

    private long postAndReadId(String path, Object body, String token) throws Exception {
        String response = mockMvc.perform(post(path)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(response).path("data").path("id").asLong();
        assertTrue(id > 0);
        return id;
    }

    private Session login(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("username", username, "password", password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode data = objectMapper.readTree(response).path("data");
        assertEquals(username, data.path("user").path("username").asText());
        return new Session(data.path("token").asText(), data.path("user").path("id").asLong());
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private record Session(String token, long userId) {}
}
