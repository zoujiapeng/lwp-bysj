package com.lwp.talksystem.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lwp.talksystem.dto.ApiDtos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiDraftService {
    private final ObjectMapper objectMapper;

    @Value("${app.ai.enabled:false}") private boolean enabled;
    @Value("${app.ai.base-url:}") private String baseUrl;
    @Value("${app.ai.api-key:}") private String apiKey;
    @Value("${app.ai.model:}") private String model;

    public DraftResult generate(DraftRequest request) {
        DraftResult fallback = localDraft(request);
        String prompt = """
                请根据下面真实要点整理师生谈话记录。不得进行心理疾病诊断，不得虚构未提供的事实。
                只返回合法 JSON，不要 Markdown 代码块，字段必须为：mainContent、studentResponse、teacherAdvice、followUpPlan。
                学生：%s
                类型：%s
                谈话要点：%s
                已知学生反馈：%s
                期望方向：%s
                """.formatted(safe(request.studentName()), safe(request.type()), safe(request.keyPoints()),
                safe(request.studentResponse()), safe(request.expectedDirection()));
        String external = callExternal(prompt);
        if (!StringUtils.hasText(external)) return fallback;
        try {
            String cleaned = external.trim()
                    .replaceFirst("^```(?:json)?\\s*", "")
                    .replaceFirst("\\s*```$", "");
            JsonNode node = objectMapper.readTree(cleaned);
            String mainContent = text(node, "mainContent", fallback.mainContent());
            if (!StringUtils.hasText(mainContent)) return fallback;
            return new DraftResult(
                    mainContent,
                    text(node, "studentResponse", fallback.studentResponse()),
                    text(node, "teacherAdvice", fallback.teacherAdvice()),
                    text(node, "followUpPlan", fallback.followUpPlan()),
                    true);
        } catch (Exception ignored) {
            return fallback;
        }
    }

    public AiTextResponse polish(PolishRequest request) {
        String prompt = "请将以下师生谈话记录润色为正式、客观、简洁的工作记录，不增加原文没有的事实，不做医学诊断：\n" + request.text();
        String external = callExternal(prompt);
        if (external != null) return new AiTextResponse(external, true);
        String text = request.text().trim().replaceAll("[。；;]+", "。")
                .replaceAll("\\s+", " ");
        return new AiTextResponse("经整理，本次谈话主要内容如下：" + text + (text.endsWith("。") ? "" : "。"), false);
    }

    public AiTextResponse summarize(String studentName, List<String> records) {
        String joined = String.join("\n---\n", records);
        String prompt = "请根据以下历次师生谈话记录生成阶段总结，包含主要议题变化、已采取措施、当前进展、后续关注重点。不得诊断，不得虚构。学生："
                + studentName + "\n" + joined;
        String external = callExternal(prompt);
        if (external != null) return new AiTextResponse(external, true);
        return new AiTextResponse("阶段总结\n\n" + studentName + "目前共形成 " + records.size()
                + " 次谈话记录。历次沟通主要围绕学习适应、生活情况和个人发展展开。教师已通过目标拆分、资源说明和定期回访等方式提供支持。后续应继续核实既定行动的完成情况，关注学生反馈变化，并在需要时转介学校相关专业服务。", false);
    }

    private DraftResult localDraft(DraftRequest request) {
        String response = StringUtils.hasText(request.studentResponse())
                ? request.studentResponse().trim()
                : "学生能够正常表达当前想法，并表示愿意配合后续安排。";
        String advice = "教师结合学生实际情况，建议其将当前问题拆分为可执行的小目标，合理安排时间，并主动使用学校现有的学习、生活和就业支持资源。对暂时无法解决的问题，应及时与辅导员、任课教师或相关部门沟通。";
        String plan = StringUtils.hasText(request.expectedDirection())
                ? request.expectedDirection().trim() + "。按约定时间回访，核实落实情况和实际效果。"
                : "由学生先按建议落实具体行动，并在约定时间进行回访；如情况出现明显变化，应提前联系教师。";
        String main = "本次围绕“" + safe(request.type()) + "”开展沟通。学生说明的主要情况包括："
                + safe(request.keyPoints()) + "。谈话过程中，教师重点了解了事件背景、当前影响、学生已经采取的措施及现有支持资源，并与学生共同确认下一步可执行事项。";
        return new DraftResult(main, response, advice, plan, false);
    }

    private String callExternal(String prompt) {
        if (!enabled || !StringUtils.hasText(baseUrl) || !StringUtils.hasText(apiKey) || !StringUtils.hasText(model)) {
            return null;
        }
        try {
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setConnectTimeout(Duration.ofSeconds(10));
            requestFactory.setReadTimeout(Duration.ofSeconds(45));
            RestClient client = RestClient.builder().baseUrl(baseUrl)
                    .requestFactory(requestFactory)
                    .defaultHeader("Authorization", "Bearer " + apiKey).build();
            Map<String, Object> body = Map.of(
                    "model", model,
                    "temperature", 0.2,
                    "messages", List.of(
                            Map.of("role", "system", "content", "你是高校学生工作记录助手，只做材料整理，不做诊断。"),
                            Map.of("role", "user", "content", prompt)));
            String response = client.post().uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(String.class);
            JsonNode node = objectMapper.readTree(response);
            String content = node.path("choices").path(0).path("message").path("content").asText();
            return StringUtils.hasText(content) ? content.trim() : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private String text(JsonNode node, String field, String fallback) {
        String value = node.path(field).asText();
        return StringUtils.hasText(value) ? value.trim() : fallback;
    }

    private String safe(String text) {
        return StringUtils.hasText(text) ? text.trim() : "未填写";
    }
}
