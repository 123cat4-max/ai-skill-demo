package com.example.myproject.enums;

import lombok.Getter;

@Getter
public enum SkillIdEnum {
    ADD_BLACK_WHITE_SKILL_ID("add-black-skill"),
    REMOVE_BLACK_WHITE_SKILL_ID("remove-black-skill"),
    DOWNLOAD_RECHARGE_SKILL_ID("download-recharge"),
    DOWNLOAD_TRANS_SKILL_ID("download_trans_record_skill"),
    ;

    private final String id;

    SkillIdEnum(String id) {
        this.id = id;
    }

}
