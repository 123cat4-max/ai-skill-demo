package com.example.myproject.domain.model;

import com.example.myproject.domain.param.SkillParameter;
import com.example.myproject.enums.SkillStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkillInfo {
    /**
     * 技能唯一标识
     * 如：verify_flight_change
     */
    private String id;

    /**
     * 技能名称（展示用）
     * 如：航变核查
     */
    private String name;

    /**
     * 技能描述（AI用）
     * 如：核查航班变更信息，包括连接服务器查找原始报文、比对数据等
     */
    private String description;

    /**
     * 技能版本
     */
    private String version;

    /**
     * 技能分类
     * 如：flight_ops, log_analysis, system_check
     */
    private String category;

    /**
     * 技能标签（用于搜索和匹配）
     */
    private List<String> tags;

    /**
     * 输入参数定义
     */
    private List<SkillParameter> parameters;

    /**
     * 技能执行方式
     * SYNC - 同步执行
     * ASYNC - 异步执行
     * STREAM - 流式执行
     */
    private String executionMode;

    /**
     * 超时时间（毫秒）
     */
    private Long timeout;

    /**
     * 是否需要认证
     */
    private boolean requireAuth;

    /**
     * 所需权限列表
     */
    private List<String> requiredPermissions;

    /**
     * 技能元数据
     */
    private Map<String, Object> metadata;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 技能状态
     */
    private SkillStatus status;

    /**
     * 执行优先级（原priority字段）
     */
    private Integer priority;

    /**
     * 依赖的其他技能（原dependencies字段）
     */
    private List<String> dependencies;
}