package com.example.myproject.domain.param;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author zhouxy
 * @date 2026年04月01日 下午4:45
 */
@Data
@Builder
@AllArgsConstructor
public class FeishuParam {
    /**
     * 描述
     */
    private String desc;
    /**
     * 用户openID
     */
    private String openId;

    /**
     * 消息ID
     */
    private String messageId;

    /**
     * 消息类型
     */
    private String messageType;
}
