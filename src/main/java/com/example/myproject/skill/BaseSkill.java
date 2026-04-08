package com.example.myproject.skill;


import com.example.myproject.domain.model.SkillInfo;
import com.example.myproject.domain.param.SkillParameter;
import com.example.myproject.domain.result.SkillResult;
import com.example.myproject.domain.param.FeishuParam;

import java.util.List;
import java.util.Map;

/**
 * 技能基类，所有具体技能都需要继承此类
 */
public abstract class BaseSkill {

    /**
     * 获取技能信息
     */
    public abstract SkillInfo getSkillInfo();

    /**
     * 执行技能
     *
     * @return 执行结果
     */
    public abstract SkillResult execute(FeishuParam param) ;

    /**
     * 验证技能执行结果
     *
     * @param result 执行结果
     * @return 验证是否通过
     */
    public boolean validateResult(SkillResult result) {
        // 默认验证：检查结果是否完整
        return result != null &&
                result.getSkillId() != null &&
                result.getMessage() != null;
    }

    /**
     * 获取技能执行超时时间（毫秒）
     */
    public long getTimeout() {
        SkillInfo skillInfo = getSkillInfo();
        return skillInfo.getTimeout() != null ?
                skillInfo.getTimeout() :
                30000; // 默认30秒
    }

    /**
     * 技能是否支持重试
     */
    public boolean isRetryable() {
        return true;
    }

    /**
     * 获取最大重试次数
     */
    public int getMaxRetries() {
        return 3;
    }

    /**
     * 技能之间的依赖关系
     */
    public List<String> getDependencies() {
        SkillInfo skillInfo = getSkillInfo();
        return skillInfo.getDependencies() != null ?
                skillInfo.getDependencies() :
                new java.util.ArrayList<>();
    }

    /**
     * 技能执行优先级（数值越小优先级越高）
     */
    public int getExecutionPriority() {
        SkillInfo skillInfo = getSkillInfo();
        return skillInfo.getPriority() != null ?
                skillInfo.getPriority() :
                5; // 默认优先级
    }

    /**
     * 技能执行是否需要人工确认
     */
    public boolean requiresHumanConfirmation() {
        return false;
    }

    /**
     * 获取技能分类
     */
    public String getCategory() {
        SkillInfo skillInfo = getSkillInfo();
        return skillInfo.getCategory() != null ?
                skillInfo.getCategory() :
                "general";
    }

    /**
     * 构建技能执行参数说明
     */
    public String buildParamDescription() {
        SkillInfo skillInfo = getSkillInfo();
        if (skillInfo.getParameters() == null || skillInfo.getParameters().isEmpty()) {
            return "无需参数";
        }

        StringBuilder sb = new StringBuilder("所需参数:\n");
        for (SkillParameter param : skillInfo.getParameters()) {
            sb.append(String.format("- %s (%s): %s %s\n",
                    param.getName(),
                    param.getType(),
                    param.isRequired() ? "[必填]" : "[可选]",
                    param.getDescription()
            ));
        }
        return sb.toString();
    }

    /**
     * 构建技能执行报告
     */
    public String buildReport(SkillResult result) {
        return String.format(
                "技能: %s\n" +
                        "版本: %s\n" +
                        "状态: %s\n" +
                        "耗时: %dms\n" +
                        "结果: %s\n" +
                        "数据: %s",
                result.getSkillId(),
                getSkillInfo().getVersion(),
                result.isSuccess() ? "成功" : "失败",
                result.getEndTime() - result.getStartTime(),
                result.getMessage(),
                result.getData() != null ? result.getData().toString() : "无"
        );
    }

    /**
     * 获取技能标签
     */
    public List<String> getTags() {
        SkillInfo skillInfo = getSkillInfo();
        return skillInfo.getTags() != null ?
                skillInfo.getTags() :
                new java.util.ArrayList<>();
    }

    /**
     * 获取技能执行模式
     */
    public String getExecutionMode() {
        SkillInfo skillInfo = getSkillInfo();
        return skillInfo.getExecutionMode() != null ?
                skillInfo.getExecutionMode() :
                "SYNC";
    }

    /**
     * 检查是否需要认证
     */
    public boolean requiresAuth() {
        SkillInfo skillInfo = getSkillInfo();
        return skillInfo.isRequireAuth();
    }

    /**
     * 获取所需权限
     */
    public List<String> getRequiredPermissions() {
        SkillInfo skillInfo = getSkillInfo();
        return skillInfo.getRequiredPermissions() != null ?
                skillInfo.getRequiredPermissions() :
                new java.util.ArrayList<>();
    }

    /**
     * 获取技能元数据
     */
    public Map<String, Object> getMetadata() {
        SkillInfo skillInfo = getSkillInfo();
        return skillInfo.getMetadata() != null ?
                skillInfo.getMetadata() :
                new java.util.HashMap<>();
    }

    /**
     * 获取技能执行建议
     */
    public String getExecutionSuggestion() {
        SkillInfo skillInfo = getSkillInfo();
        return String.format(
                "技能: %s (v%s)\n" +
                        "分类: %s\n" +
                        "执行模式: %s\n" +
                        "优先级: %d\n" +
                        "负责人: %s\n" +
                        "超时: %dms\n" +
                        "%s",
                skillInfo.getName(),
                skillInfo.getVersion(),
                skillInfo.getCategory(),
                skillInfo.getExecutionMode(),
                skillInfo.getPriority(),
                skillInfo.getTimeout(),
                buildParamDescription()
        );
    }
}