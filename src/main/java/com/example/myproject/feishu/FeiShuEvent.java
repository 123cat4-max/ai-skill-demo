package com.example.myproject.feishu;

import cn.hutool.core.map.MapUtil;
import com.example.myproject.agent.AITroubleshootingAgent;
import com.example.myproject.config.DeepSeekService;
import com.example.myproject.domain.model.SkillInfo;
import com.example.myproject.domain.param.FeishuParam;
import com.example.myproject.manager.SkillManager;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.lark.oapi.core.utils.Jsons;
import com.lark.oapi.event.EventDispatcher;
import com.lark.oapi.service.im.ImService;
import com.lark.oapi.service.im.v1.model.P2MessageReceiveV1;
import com.lark.oapi.service.im.v1.model.ext.MessageText;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
public class FeiShuEvent {

    private static final String APP_ID = "cli_a938d549b578dbd2";
    private static final String APP_SECRET = "aaqkbSyKm9ci8ofPsMH70fD7FPJo3YHj";
    private static final String PERMISSION_KEY = "flight_ticket:distri:bdos:permission";

    @Autowired
    private SendMsgAgent sendMsgAgent;

    @Autowired
    private AITroubleshootingAgent aiTroubleshootingAgent;
    @Autowired
    private SkillManager skillManager;

    @Autowired
    private DeepSeekService deepSeekService;
//
    /**
     * WebSocket客户端
     */
    private com.lark.oapi.ws.Client wsClient;

    /**
     * 初始化锁
     */
    private static final Object INIT_LOCK = new Object();

    /**
     * 连接状态
     */
    private static volatile boolean isRunning = false;

    /**
     * 初始化标志 - 确保只初始化一次
     */
    private static final AtomicBoolean initialized = new AtomicBoolean(false);

    /**
     * 消息处理锁 - 防止同一消息被多个连接重复处理
     */
    private static final ConcurrentMap<String, Boolean> processingMessages = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        log.info("初始化WebSocket连接...");

        try {
            // 初始化事件处理器
            EventDispatcher eventHandler = EventDispatcher.newBuilder("", "")
                    .onP2MessageReceiveV1(new ImService.P2MessageReceiveV1Handler() {
                        @Override
                        public void handle(P2MessageReceiveV1 event) throws Exception {
                            log.info("[ onP2MessageReceiveV1 access ], data: {}",
                                    Jsons.DEFAULT.toJson(event.getEvent()));
                            String openId = event.getEvent().getSender().getSenderId().getOpenId();
                            String content = event.getEvent().getMessage().getContent();
                            String messageId = event.getEvent().getMessage().getMessageId();

                            List<SkillInfo> skillInfos = getSkills(FeishuParam.builder().desc(content).build());
                            if(CollectionUtils.isEmpty(skillInfos)){
                                //无权限查询
                                sendMsgAgent.replyMessage(messageId, "抱歉，未匹配到技能处理，请联系技术负责人添加技能或者登陆开发运营平台处理");
                            }
                            // 异步处理消息（防止阻塞事件线程）
                            CompletableFuture.runAsync(() -> {
                                processMessageOnce(event, skillInfos);
                            });
                            log.info("发送消息完成");
                        }
                    })
                    .build();

            // 初始化WebSocket客户端
            wsClient = new com.lark.oapi.ws.Client.Builder(APP_ID, APP_SECRET)
                    .eventHandler(eventHandler)
                    .build();
            // 启动连接
            wsClient.start();
            log.info("WebSocket连接启动成功，开始监听消息");
        } catch (Exception e) {
            log.error("初始化WebSocket连接失败", e);
            initialized.set(false); // 重置标志，允许重试
        }
    }

    private List<SkillInfo> getSkills(FeishuParam param) {
        // 1. AI分析问题，推荐技能
        String aiAnalysis = deepSeekService.callWithSkills(
                buildProblemPrompt(param),
                skillManager.getAllSkills()
        );

        // 2. 解析AI推荐的技能
        List<SkillInfo> recommendedSkills = skillManager.recommendSkills(aiAnalysis);
        return recommendedSkills;
    }

    private String buildProblemPrompt(FeishuParam param) {
        return String.format(
                "故障描述: %s\n\n" +
                        "请分析这个问题应该使用哪些技能排查，按优先级排序。",
                param.getDesc());
    }


    /**
     * 确保消息只被处理一次
     */
    private void processMessageOnce(P2MessageReceiveV1 event, List<SkillInfo> skillInfos) {
        String messageId = event.getEvent().getMessage().getMessageId();
        // 使用消息ID作为锁，确保同一消息只被处理一次
        if (processingMessages.putIfAbsent(messageId, true) != null) {
            log.info("消息 {} 正在被其他连接处理，跳过", messageId);
            return;
        }

        try {
            processMessageAsync(event, skillInfos);
        } finally {
            // 处理完成后移除（可以设置过期时间，防止内存泄漏）
            processingMessages.remove(messageId);
        }
    }

    /**
     * 启动WebSocket连接
     */
    public void start() {
        if (wsClient == null) {
            log.error("WebSocket客户端未初始化");
            return;
        }

        if (isRunning) {
            log.warn("WebSocket连接已在运行中");
            return;
        }

        synchronized (INIT_LOCK) {
            if (isRunning) {
                return;
            }

            try {
                log.info("Starting bot...");
                wsClient.start();
                isRunning = true;
                log.info("Bot started successfully");
            } catch (Exception e) {
                log.error("启动WebSocket连接失败", e);
                isRunning = false;
            }
        }
    }

    private void processMessageAsync(P2MessageReceiveV1 event, List<SkillInfo> skillInfos) {
        try {
            String content = event.getEvent().getMessage().getContent();
            Map<String, String> respContent;

            try {
                respContent = new Gson().fromJson(content, new TypeToken<Map<String, String>>() {
                }.getType());
            } catch (JsonSyntaxException e) {
                respContent = MapUtil.of("text", "解析消息失败，请发送文本消息\nparse message failed, please send text message");
            }

            // 检查消息类型是否为文本
            if (!event.getEvent().getMessage().getMessageType().equals("text")) {
                respContent = MapUtil.of("text", "解析消息失败，请发送文本消息\nparse message failed, please send text message");
            }

            String receiveId = event.getEvent().getMessage().getChatId();
            // 可以在这里调用AI处理逻辑
            String desc = respContent.get("text");
            String openId = event.getEvent().getSender().getSenderId().getOpenId();
            FeishuParam feishuParam = FeishuParam.builder().openId(openId).desc(desc).build();
            Map<String, Object> map = aiTroubleshootingAgent.handleTroubleTicket(feishuParam, skillInfos);
            MessageText.Builder content1 = new MessageText.Builder();
            content1.textLine("标题【" + desc + "】");
            content1.textLine("处理结果如下：");
            map.forEach((key, v) -> {
                content1.textLine(key + "    " + v);
            });
            sendMsgAgent.sendMessageToUserByReceiveIdSync(receiveId, content1.build());
        } catch (Exception e) {
            log.error("处理消息异常", e);
        }
    }
}