package com.example.myproject.domain.result;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class SkillResult {
    /**
     * 技能ID
     */
    private String skillId;
    /**
     * 是否成功
     */
    private boolean success;
    /**
     * 执行消息
     */
    private String message;
    /**
     * 执行结果数据
     */
    private Map<String, Object> data;
    /**
     * 错误信息
     */
    private Throwable error;
    /**
     * 开始时间
     */
    private long startTime;
    /**
     * 结束时间
     */
    private long endTime;

    public SkillResult() {
        this.startTime = System.currentTimeMillis();
        this.data = new HashMap<>();
    }
}