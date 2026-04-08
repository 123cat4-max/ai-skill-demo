package com.example.myproject.enums;

import lombok.Getter;

/**
 * 技能状态枚举
 */
@Getter
public enum FeishuUser {
    /**
     * 开发中 - 技能正在开发，不可用
     */
    ZHOU_XUE_YING("ou_543243d9e6c9dc7a3fd1fc59f5a9caf2", "zhouxy@133.cn"),
    ;

    private final String openId;
    private final String userName;

    FeishuUser(String openId, String userName) {
        this.openId = openId;
        this.userName = userName;
    }

    /**
     * 根据code获取枚举
     */
    public static String getUserNameByOpenId(String openId) {
        for (FeishuUser user : values()) {
            if (user.getOpenId().equals(openId)) {
                return user.getUserName();
            }
        }
        throw new IllegalArgumentException("未知的用户信息: " + openId);
    }
}