package com.example.myproject.feishu;

import com.lark.oapi.core.utils.Jsons;
import com.lark.oapi.service.im.v1.model.ReplyMessageReq;
import com.lark.oapi.service.im.v1.model.ReplyMessageReqBody;
import com.lark.oapi.service.im.v1.model.ReplyMessageResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;

/**
 * @author zhouxy
 * @date 2026年03月17日 上午11:02
 */
@Slf4j
@Component
public class SendMsgAgent {
    @Autowired
    @Qualifier("sendMsgExecutor")
    private TaskExecutor sendMsgExecutor;

    @Autowired
    private FeishuClientManager feishuClientManager;

    /**
     * 回复消息（用于回复收到的消息）
     */
    public void replyMessage(String messageId, String replyContent) {
        sendMsgExecutor.execute(() -> {
            try {
                ReplyMessageReq req = ReplyMessageReq.newBuilder()
                        .messageId(messageId)
                        .replyMessageReqBody(ReplyMessageReqBody.newBuilder()
                                .content(replyContent)
                                .msgType("text")
                                .build())
                        .build();

                ReplyMessageResp resp = feishuClientManager.getHttpClient().im().message().reply(req);
                if (resp.getCode() != 0) {
                    log.error("回复消息失败, logId: {}, error: {}",
                            resp.getRequestId(), Jsons.DEFAULT.toJson(resp.getError()));
                } else {
                    log.info("回复消息成功，消息ID: {}", messageId);
                }
            } catch (Exception e) {
                log.error("回复消息异常", e);
            }
        });
    }

    /**
     * 主动发送消息给用户（异步）
     *
     * @param userId  用户ID
     * @param content 消息内容
     */
    public void sendMessageToUserAsync(String userId, String content) {
        sendMsgExecutor.execute(() -> {
            boolean success = feishuClientManager.sendMessageToUserByUserId(userId, content);
            if (success) {
                log.info("异步发送消息给用户成功，用户ID: {}", userId);
            } else {
                log.error("异步发送消息给用户失败，用户ID: {}", userId);
            }
        });
    }

    /**
     * 主动发送消息给用户（同步）
     *
     * @param userId  用户ID
     * @param content 消息内容
     * @return 是否发送成功
     */
    public boolean sendMessageToUserSync(String userId, String content) {
        return feishuClientManager.sendMessageToUserByUserId(userId, content);
    }

    /**
     * 主动发送消息给用户（同步）
     *
     * @param receiveId 用户ID
     * @param content   消息内容
     * @return 是否发送成功
     */
    public boolean sendMessageToUserByReceiveIdSync(String receiveId, String content) {
        return feishuClientManager.sendMessageToUserByReceiveId(receiveId, content);
    }


    /**
     * 主动发送消息到群聊（异步）
     *
     * @param chatId  群聊ID
     * @param content 消息内容
     */
    public void sendMessageToChatAsync(String chatId, String content) {
        sendMsgExecutor.execute(() -> {
            boolean success = feishuClientManager.sendMessageToChat(chatId, content);
            if (success) {
                log.info("异步发送消息到群聊成功，群聊ID: {}", chatId);
            } else {
                log.error("异步发送消息到群聊失败，群聊ID: {}", chatId);
            }
        });
    }

    /**
     * 主动发送消息到群聊（同步）
     *
     * @param chatId  群聊ID
     * @param content 消息内容
     * @return 是否发送成功
     */
    public boolean sendMessageToChatSync(String chatId, String content) {
        return feishuClientManager.sendMessageToChat(chatId, content);
    }

    /**
     * 发送富文本消息给用户
     *
     * @param userId  用户ID
     * @param title   消息标题
     * @param content 消息内容（支持多行）
     */
    public void sendRichMessageToUser(String userId, String title, String content) {
        sendMsgExecutor.execute(() -> {
            try {
                // 构建富文本消息
                String richContent = new com.lark.oapi.service.im.v1.model.ext.MessageText.Builder()
                        .textLine(title)
                        .textLine("")  // 空行
                        .textLine(content)
                        .build();

                boolean success = feishuClientManager.sendMessageToUserByUserId(userId, richContent);
                if (success) {
                    log.info("发送富文本消息给用户成功，用户ID: {}", userId);
                } else {
                    log.error("发送富文本消息给用户失败，用户ID: {}", userId);
                }
            } catch (Exception e) {
                log.error("发送富文本消息异常", e);
            }
        });
    }
}