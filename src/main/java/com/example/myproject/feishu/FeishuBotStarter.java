package com.example.myproject.feishu;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FeishuBotStarter implements CommandLineRunner {

    private final FeiShuEvent feiShuEvent;

    public FeishuBotStarter(FeiShuEvent feiShuEvent) {
        this.feiShuEvent = feiShuEvent;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("正在启动飞书机s器人...");
        try {
            feiShuEvent.start();
            log.info("飞书机器人启动成功");
        } catch (Exception e) {
            log.error("飞书机器人启动失败", e);
            throw e;
        }
    }
}