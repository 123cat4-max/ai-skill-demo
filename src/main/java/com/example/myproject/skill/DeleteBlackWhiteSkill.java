package com.example.myproject.skill;

import com.example.myproject.config.DeepSeekService;
import com.example.myproject.domain.model.SkillInfo;
import com.example.myproject.domain.param.FeishuParam;
import com.example.myproject.domain.result.SkillResult;
import com.example.myproject.enums.SkillIdEnum;
import com.example.myproject.enums.SkillStatus;
import com.example.myproject.manager.RemoteNginxWhitelistManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 黑白名单处理
 *
 * @author zhouxy
 * @date 2026年02月11日 下午3:33
 */
@Slf4j
@Component
public class DeleteBlackWhiteSkill extends BaseSkill {
    @Autowired
    private DeepSeekService deepSeekService;

    @Autowired
    private RemoteNginxWhitelistManager remoteNginxWhitelistManager;

    @Override
    public SkillInfo getSkillInfo() {
        SkillInfo skillInfo = new SkillInfo();
        skillInfo.setDescription("删除IP白名单");
        skillInfo.setName("删除IP白名单");
        skillInfo.setStatus(SkillStatus.ACTIVE);
        skillInfo.setTags(Arrays.asList("删除IP白名单", "删除ip", "删除白名单"));
        skillInfo.setCategory("delete_ip");
        skillInfo.setId(SkillIdEnum.REMOVE_BLACK_WHITE_SKILL_ID.getId());
        return skillInfo;
    }

    @Override
    public SkillResult execute(FeishuParam param) {
        String description = param.getDesc();
        String openId = param.getOpenId();
        //第一步：解析description，抽取参数
        StringBuilder sb = new StringBuilder();
        sb.append("你是一个问题排查人，问题描述：");
        sb.append(param.getDesc());
        sb.append("\n");
        sb.append("请提炼出ip列表,使用逗号分割，参考如下格式：192.168.0.1,192.168.0.2等，除了ip列表不要有其他返回");

        String ipList = deepSeekService.chat(sb.toString());
        log.info("analysis:{}", ipList);

        String[] ips = ipList.split(",");
        //组装入参：
        StringBuilder result = new StringBuilder();
        for (String ip : ips) {
            boolean success = remoteNginxWhitelistManager.removeIpFromDistribution(ip);
            result.append(ip);
            result.append(":");
            result.append(success ? "删除成功" : "删除失败");
        }
        SkillResult skillResult = new SkillResult();
        skillResult.setSkillId(SkillIdEnum.REMOVE_BLACK_WHITE_SKILL_ID.getId());
        skillResult.setMessage(description);
        Map<String, Object> fileResult = new HashMap<>();
        fileResult.put("处理结果", result);

        skillResult.setData(fileResult);
        skillResult.setSuccess(true);
        return skillResult;
    }
}
