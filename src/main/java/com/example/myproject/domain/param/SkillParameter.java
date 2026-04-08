package com.example.myproject.domain.param;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkillParameter {
    /**
     * 参数名称
     */
    private String name;

    /**
     * 参数类型
     * 如：string, number, boolean, array, object
     */
    private String type;

    /**
     * 参数描述
     */
    private String description;

    /**
     * 是否必填
     */
    private boolean required;

    /**
     * 默认值
     */
    private Object defaultValue;

    /**
     * 参数示例
     */
    private String example;

    /**
     * 参数约束（正则表达式等）
     */
    private String constraint;

    /**
     * 参数来源
     * USER_INPUT - 用户输入
     * CONTEXT - 从上下文中提取
     * SYSTEM - 系统自动生成
     */
    private String source;
}