package com.example.myproject.config;

import com.example.myproject.domain.model.SkillInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeepSeekService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekService.class);

    @Value("${ai.deepseek.api-key}")
    private String apiKey;

    @Value("${ai.deepseek.base-url}")
    private String baseUrl;

    private final RestTemplate restTemplate;

    public DeepSeekService() {
        this.restTemplate = new RestTemplate();
    }

    // 基础对话
    public String chat(String message) {
        Map<String, Object> request = new HashMap<>();
        request.put("model", "deepseek-chat");

        Map<String, String> messageMap = new HashMap<>();
        messageMap.put("role", "user");
        messageMap.put("content", message);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(messageMap);
        request.put("messages", messages);
        request.put("temperature", 0.3);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

        try {
            Map response = restTemplate.postForObject(
                    baseUrl + "/chat/completions",
                    entity,
                    Map.class
            );

            return extractResponseText(response);
        } catch (Exception e) {
            log.error("DeepSeek API调用失败", e);
            return "抱歉，AI服务暂时不可用。";
        }
    }

    // 带Skills上下文的高级调用
    public String callWithSkills(String userMessage, List<SkillInfo> availableSkills) {
        // 构建系统提示词，告诉AI有哪些Skills可用
        String systemPrompt = buildSystemPrompt(availableSkills);

        Map<String, Object> request = new HashMap<>();
        request.put("model", "deepseek-chat");

        List<Map<String, String>> messages = new ArrayList<>();

        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt);
        messages.add(systemMessage);

        Map<String, String> userMessageMap = new HashMap<>();
        userMessageMap.put("role", "user");
        userMessageMap.put("content", userMessage);
        messages.add(userMessageMap);

        request.put("messages", messages);
        request.put("temperature", 0.1);  // 降低随机性，更稳定

        // ... 调用API（需要添加与chat方法类似的API调用逻辑）
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

        try {
            Map response = restTemplate.postForObject(
                    baseUrl + "/chat/completions",
                    entity,
                    Map.class
            );

            String result = extractResponseText(response);
            log.info("result:{}", result);
            return result;
        } catch (Exception e) {
            log.error("DeepSeek API调用失败", e);
            return "抱歉，AI服务暂时不可用。";
        }
    }
    /**
     * 构建系统提示词，要求AI返回技能ID
     */
    private String buildSystemPrompt(List<SkillInfo> skills) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个智能运维助手，专门处理开发运营相关问题。以下是可用的工具：\n\n");

        // 构建技能列表，包含ID、名称和描述
        for (SkillInfo skill : skills) {
            prompt.append(String.format("工具ID: %s\n", skill.getId()));
            prompt.append(String.format("工具名称: %s\n", skill.getName()));
            prompt.append(String.format("工具描述: %s\n", skill.getDescription()));
            prompt.append(String.format("工具标签: %s\n", skill.getTags()));

            // 添加标签信息（如果有）
            if (skill.getTags() != null && !skill.getTags().isEmpty()) {
                prompt.append(String.format("适用场景: %s\n", String.join(", ", skill.getTags())));
            }

            prompt.append("\n");
        }

        prompt.append("请根据用户的问题，分析并推荐最合适的工具。\n");
        prompt.append("请严格按照以下JSON格式回复，只包含recommended_skill_ids字段：\n");
        prompt.append("{\n");
        prompt.append("  \"recommendedSkillIds\": [\"skill_id_1\", \"skill_id_2\", ...]\n");
        prompt.append("}\n\n");
        prompt.append("注意：\n");
        prompt.append("1. 只返回JSON格式，不要有其他内容\n");
        prompt.append("2. 推荐1-3个最相关的技能\n");
        prompt.append("3. 按优先级从高到低排序\n");
        prompt.append("4. 如果问题明确，只推荐1个技能\n");

        return prompt.toString();
    }

    private String extractResponseText(Map response) {
        if (response == null || !response.containsKey("choices")) {
            return "AI返回格式异常";
        }

        List<Map> choices = (List<Map>) response.get("choices");
        if (choices == null || choices.isEmpty()) {
            return "AI未返回有效内容";
        }

        Map firstChoice = choices.get(0);
        if (firstChoice == null || !firstChoice.containsKey("message")) {
            return "AI返回格式异常";
        }

        Map message = (Map) firstChoice.get("message");
        if (message == null || !message.containsKey("content")) {
            return "AI未返回有效内容";
        }

        return (String) message.get("content");
    }
}