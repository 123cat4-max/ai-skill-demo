package com.example.myproject.agent;

import com.example.myproject.domain.model.SkillInfo;
import com.example.myproject.domain.result.SkillResult;
import com.example.myproject.domain.param.FeishuParam;
import com.example.myproject.manager.SkillManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AITroubleshootingAgent {

    @Autowired
    private SkillManager skillManager;

    /**
     * 处理故障工单
     */
    public Map<String, Object> handleTroubleTicket(FeishuParam param, List<SkillInfo> recommendedSkills) {
        //解析description
        Map<String, Object> result = new HashMap<>();
        List<SkillResult> executionResults = new ArrayList<>();

        // 3. 按顺序执行技能
        for (SkillInfo skill : recommendedSkills) {
            SkillResult skillResult = executeSkill(skill, param);
            executionResults.add(skillResult);

            // 如果技能执行成功且解决了问题，提前结束
            if (skillResult.isSuccess()) {
                //发送消息给用户
                return skillResult.getData();
            } else {
                Map<String, Object> error = new HashMap<>();
                error.put("error", skillResult.getError());
                error.put("msg", "消息处理错误");
                log.info("消息处理错误");
                return error;
            }
        }
        return result;
    }

    private SkillResult executeSkill(SkillInfo skill, FeishuParam param) {
        // 执行技能
        SkillResult result = skillManager.getSkillInstance(skill.getId()).execute(param);
        return result;
    }

    private boolean isProblemSolved(SkillResult skillResult) {
        // 判断问题是否已解决
        if (!skillResult.isSuccess()) {
            return false;
        }

        Map<String, Object> data = skillResult.getData();
        if (data != null && data.containsKey("findings")) {
            String findings = (String) data.get("findings");
            // 如果发现明确的问题原因和解决方案，认为已解决
            return findings.contains("原因已找到") ||
                    findings.contains("问题已定位") ||
                    findings.contains("解决方案");
        }

        return false;
    }

}
