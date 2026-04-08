package com.example.myproject.enums;

import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 技能状态枚举
 */
@Getter
public enum SkillStatus {
    /**
     * 开发中 - 技能正在开发，不可用
     */
    DEVELOPING("DEVELOPING", "开发中", 0),

    /**
     * 测试中 - 技能正在测试，有限可用
     */
    TESTING("TESTING", "测试中", 1),

    /**
     * 活跃 - 技能已上线，正常可用
     */
    ACTIVE("ACTIVE", "活跃", 2),

    /**
     * 维护中 - 技能正在维护，暂时不可用
     */
    MAINTENANCE("MAINTENANCE", "维护中", 3),

    /**
     * 已弃用 - 技能已弃用，不建议使用
     */
    DEPRECATED("DEPRECATED", "已弃用", 4),

    /**
     * 已禁用 - 技能被禁用，不可用
     */
    DISABLED("DISABLED", "已禁用", 5),

    /**
     * 实验性 - 技能处于实验阶段，功能可能不稳定
     */
    EXPERIMENTAL("EXPERIMENTAL", "实验性", 6),

    /**
     * 受限 - 技能有限制条件，需要特定权限或条件
     */
    RESTRICTED("RESTRICTED", "受限", 7),

    /**
     * 归档 - 技能已归档，仅历史查询可用
     */
    ARCHIVED("ARCHIVED", "归档", 8);

    private final String code;
    private final String description;
    private final int order;

    SkillStatus(String code, String description, int order) {
        this.code = code;
        this.description = description;
        this.order = order;
    }

    /**
     * 根据code获取枚举
     */
    public static SkillStatus fromCode(String code) {
        for (SkillStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的技能状态: " + code);
    }

    /**
     * 根据description获取枚举
     */
    public static SkillStatus fromDescription(String description) {
        for (SkillStatus status : values()) {
            if (status.getDescription().equals(description)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的技能状态描述: " + description);
    }

    /**
     * 检查状态是否可用
     */
    public boolean isAvailable() {
        return this == ACTIVE ||
               this == TESTING ||
               this == EXPERIMENTAL ||
               this == RESTRICTED;
    }

    /**
     * 检查状态是否不可用
     */
    public boolean isUnavailable() {
        return this == DISABLED ||
               this == MAINTENANCE ||
               this == DEPRECATED;
    }

    /**
     * 检查状态是否在开发中
     */
    public boolean isInDevelopment() {
        return this == DEVELOPING ||
               this == TESTING ||
               this == EXPERIMENTAL;
    }

    /**
     * 检查状态是否已上线
     */
    public boolean isReleased() {
        return this == ACTIVE ||
               this == RESTRICTED ||
               this == MAINTENANCE;
    }

    /**
     * 检查状态是否已废弃
     */
    public boolean isObsolete() {
        return this == DEPRECATED ||
               this == ARCHIVED;
    }

    /**
     * 获取所有可用状态
     */
    public static List<SkillStatus> getAvailableStatuses() {
        return Arrays.stream(values())
            .filter(SkillStatus::isAvailable)
            .collect(Collectors.toList());
    }

    /**
     * 获取所有不可用状态
     */
    public static List<SkillStatus> getUnavailableStatuses() {
        return Arrays.stream(values())
            .filter(SkillStatus::isUnavailable)
            .collect(Collectors.toList());
    }

    /**
     * 获取状态转换规则
     */
    public static Map<SkillStatus, List<SkillStatus>> getTransitionRules() {
        Map<SkillStatus, List<SkillStatus>> rules = new HashMap<>();

        // DEVELOPING 可以转换到 TESTING, DISABLED
        rules.put(DEVELOPING, Arrays.asList(TESTING, DISABLED));

        // TESTING 可以转换到 ACTIVE, DEVELOPING, DISABLED
        rules.put(TESTING, Arrays.asList(ACTIVE, DEVELOPING, DISABLED));

        // ACTIVE 可以转换到 MAINTENANCE, DEPRECATED, DISABLED
        rules.put(ACTIVE, Arrays.asList(MAINTENANCE, DEPRECATED, DISABLED));

        // MAINTENANCE 可以转换到 ACTIVE, DISABLED
        rules.put(MAINTENANCE, Arrays.asList(ACTIVE, DISABLED));

        // DEPRECATED 可以转换到 ARCHIVED, DISABLED
        rules.put(DEPRECATED, Arrays.asList(ARCHIVED, DISABLED));

        // DISABLED 可以转换到 DEVELOPING, TESTING, ACTIVE
        rules.put(DISABLED, Arrays.asList(DEVELOPING, TESTING, ACTIVE));

        // EXPERIMENTAL 可以转换到 ACTIVE, TESTING, DISABLED
        rules.put(EXPERIMENTAL, Arrays.asList(ACTIVE, TESTING, DISABLED));

        // RESTRICTED 可以转换到 ACTIVE, DISABLED
        rules.put(RESTRICTED, Arrays.asList(ACTIVE, DISABLED));

        // ARCHIVED 是最终状态，不能转换到其他状态
        rules.put(ARCHIVED, Collections.emptyList());

        return rules;
    }

    /**
     * 检查是否可以转换到目标状态
     */
    public boolean canTransitionTo(SkillStatus targetStatus) {
        List<SkillStatus> allowedTransitions = getTransitionRules().get(this);
        return allowedTransitions != null && allowedTransitions.contains(targetStatus);
    }

    /**
     * 获取状态的颜色（用于UI展示）
     */
    public String getColor() {
        switch (this) {
            case DEVELOPING:
                return "#ff9800"; // 橙色
            case TESTING:
                return "#2196f3"; // 蓝色
            case ACTIVE:
                return "#4caf50"; // 绿色
            case MAINTENANCE:
                return "#ffc107"; // 黄色
            case DEPRECATED:
                return "#9e9e9e"; // 灰色
            case DISABLED:
                return "#f44336"; // 红色
            case EXPERIMENTAL:
                return "#9c27b0"; // 紫色
            case RESTRICTED:
                return "#ff5722"; // 深橙色
            case ARCHIVED:
                return "#607d8b"; // 蓝灰色
            default:
                return "#000000"; // 黑色
        }
    }

    /**
     * 获取状态的图标（用于UI展示）
     */
    public String getIcon() {
        switch (this) {
            case DEVELOPING:
                return "🔨";
            case TESTING:
                return "🧪";
            case ACTIVE:
                return "✅";
            case MAINTENANCE:
                return "🔧";
            case DEPRECATED:
                return "⚠️";
            case DISABLED:
                return "❌";
            case EXPERIMENTAL:
                return "🧬";
            case RESTRICTED:
                return "🔒";
            case ARCHIVED:
                return "📁";
            default:
                return "❓";
        }
    }

    /**
     * 获取状态的优先级（用于排序）
     */
    public int getPriority() {
        return this.order;
    }

    /**
     * 获取状态描述（带图标）
     */
    public String getDisplayText() {
        return getIcon() + " " + getDescription();
    }

    /**
     * 获取所有状态的显示文本
     */
    public static Map<String, String> getAllDisplayTexts() {
        Map<String, String> displayTexts = new LinkedHashMap<>();
        for (SkillStatus status : values()) {
            displayTexts.put(status.getCode(), status.getDisplayText());
        }
        return displayTexts;
    }

    /**
     * 验证状态转换
     */
    public static void validateTransition(SkillStatus from, SkillStatus to) {
        if (!from.canTransitionTo(to)) {
            throw new IllegalStateException(
                String.format("状态转换无效: %s -> %s", from.getDescription(), to.getDescription())
            );
        }
    }

    /**
     * 获取推荐的下一个状态
     */
    public List<SkillStatus> getRecommendedNextStatuses() {
        switch (this) {
            case DEVELOPING:
                return Arrays.asList(TESTING);
            case TESTING:
                return Arrays.asList(ACTIVE);
            case ACTIVE:
                return Arrays.asList(MAINTENANCE, DEPRECATED);
            case MAINTENANCE:
                return Arrays.asList(ACTIVE);
            case DEPRECATED:
                return Arrays.asList(ARCHIVED);
            case DISABLED:
                return Arrays.asList(DEVELOPING, TESTING);
            case EXPERIMENTAL:
                return Arrays.asList(ACTIVE, TESTING);
            case RESTRICTED:
                return Arrays.asList(ACTIVE);
            default:
                return Collections.emptyList();
        }
    }
}