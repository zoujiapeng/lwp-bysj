package com.lwp.talksystem.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lwp.talksystem.dto.ApiDtos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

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

    public AiTextResponse generate(DraftRequest request) {
        String prompt = """
                请将下面的师生谈话要点整理为客观、规范、可编辑的谈话记录初稿。
                不得进行心理疾病诊断，不得虚构事实。结构必须包含：主要谈话内容、学生反馈、教师建议、后续安排。
                学生：%s
                类型：%s
                要点：%s
                学生反馈：%s
                期望方向：%s
                """.formatted(safe(request.studentName()), safe(request.type()), safe(request.keyPoints()),
                safe(request.studentResponse()), safe(request.expectedDirection()));
        String external = callExternal(prompt);
        return external == null ? new AiTextResponse(localDraft(request), false) : new AiTextResponse(external, true);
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

    private String localDraft(DraftRequest request) {
        return """
                一、主要谈话内容
                本次围绕%s开展沟通。学生说明的主要情况包括：%s。谈话过程中，教师重点了解了事件背景、当前影响以及学生已经采取的应对方式。

                二、学生反馈
                %s

                三、教师建议
                教师结合学生实际情况，建议其将当前问题拆分为可执行的小目标，合理安排时间，并主动使用学校现有的学习、生活和就业支持资源。对暂时无法解决的问题，应及时与辅导员、任课教师或相关部门沟通，不独自承担。

                四、后续安排
                %s。建议在约定时间进行回访，核实行动完成情况及实际效果；如情况出现明显变化，应提前联系教师。
                """.formatted(safe(request.type()), safe(request.keyPoints()),
                StringUtils.hasText(request.studentResponse()) ? request.studentResponse() : "学生能够正常表达当前想法，并表示愿意配合后续安排。",
                StringUtils.hasText(request.expectedDirection()) ? request.expectedDirection() : "由学生先按建议落实具体行动");
    }

    private String callExternal(String prompt) {
        if (!enabled || !StringUtils.hasText(baseUrl) || !StringUtils.hasText(apiKey) || !StringUtils.hasText(model)) {
            return null;
        }
        try {
            RestClient client = RestClient.builder().baseUrl(baseUrl).defaultHeader("Authorization", "Bearer " + apiKey).build();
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

    private String safe(String text) {
        return StringUtils.hasText(text) ? text.trim() : "未填写";
    }
}
