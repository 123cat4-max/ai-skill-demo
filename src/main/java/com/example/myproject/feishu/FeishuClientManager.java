package com.example.myproject.feishu;

import com.lark.oapi.Client;
import com.lark.oapi.core.utils.Jsons;
import com.lark.oapi.service.im.v1.enums.MsgTypeEnum;
import com.lark.oapi.service.im.v1.enums.ReceiveIdTypeEnum;
import com.lark.oapi.service.im.v1.model.CreateMessageReq;
import com.lark.oapi.service.im.v1.model.CreateMessageReqBody;
import com.lark.oapi.service.im.v1.model.CreateMessageResp;
import com.lark.oapi.service.im.v1.model.ext.MessageText;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Slf4j
@Component
public class FeishuClientManager {

    private static final String APP_ID = "cli_a938d549b578dbd2";
    private static final String APP_SECRET = "aaqkbSyKm9ci8ofPsMH70fD7FPJo3YHj";

    private Client httpClient;

    @PostConstruct
    public void init() {
        // 初始化HTTP客户端
        httpClient = Client.newBuilder(APP_ID, APP_SECRET).build();
        log.info("飞书HTTP客户端初始化完成");
    }

    /**
     * 主动发送消息给用户
     *
     * @param userId  接收者ID（可以是用户ID、群聊ID等）
     * @param content 消息内容
     * @return 是否发送成功
     */
    public boolean sendMessageToUserByUserId(String userId, String content) {
        return sendMessage(userId, content, ReceiveIdTypeEnum.USER_ID);
    }

    /**
     * 主动发送消息到群聊
     *
     * @param chatId  群聊ID
     * @param content 消息内容
     * @return 是否发送成功
     */
    public boolean sendMessageToChat(String chatId, String content) {
        return sendMessage(chatId, content, ReceiveIdTypeEnum.CHAT_ID);
    }

    /**
     * 主动发送消息到邮箱
     *
     * @param email   邮箱地址
     * @param content 消息内容
     * @return 是否发送成功
     */
    public boolean sendMessageToEmail(String email, String content) {
        return sendMessage(email, content, ReceiveIdTypeEnum.EMAIL);
    }

    /**
     * 通用发送消息方法
     *
     * @param receiveId     接收者ID
     * @param content       消息内容
     * @param receiveIdType 接收者类型
     * @return 是否发送成功
     */
    private boolean sendMessage(String receiveId, String content, ReceiveIdTypeEnum receiveIdType) {
        try {
            // 构建消息内容
            String messageContent = new MessageText.Builder()
                    .text(content)
                    .build();

            // 构建请求
            CreateMessageReq req = CreateMessageReq.newBuilder()
                    .receiveIdType(receiveIdType.getValue())
                    .createMessageReqBody(CreateMessageReqBody.newBuilder()
                            .receiveId(receiveId)
                            .msgType(MsgTypeEnum.MSG_TYPE_TEXT.getValue())
                            .content(messageContent)
                            .build())
                    .build();

            // 发送消息
            CreateMessageResp resp = httpClient.im().message().create(req);

            if (resp.getCode() == 0) {
                log.info("消息发送成功，接收者: {}, 消息ID: {}", receiveId, resp.getData().getMessageId());
                return true;
            } else {
                log.error("消息发送失败，接收者: {}, 错误码: {}, 错误信息: {}",
                        receiveId, resp.getCode(), resp.getMsg());
                return false;
            }
        } catch (Exception e) {
            log.error("发送消息异常，接收者: {}", receiveId, e);
            return false;
        }
    }


    /**
     * 主动发送消息给用户
     *
     * @param receiveId 接收者ID（可以是用户ID、群聊ID等）
     * @param content   消息内容
     * @return 是否发送成功
     */
    public boolean sendMessageToUserByReceiveId(String receiveId, String content) {
        return sendMsg(receiveId, content);
    }

    /**
     * 使用SDK调用发送消息接口。 Use SDK to call send message interface.
     * https://open.feishu.cn/document/uAjLw4CM/ukTMukTMukTM/reference/im-v1/message/create
     */
    private boolean sendMsg(String receiveId, String replyContent) {
        CreateMessageReq req = CreateMessageReq.newBuilder()
                .receiveIdType(ReceiveIdTypeEnum.CHAT_ID.getValue())
                .createMessageReqBody(CreateMessageReqBody.newBuilder()
                        .receiveId(receiveId)
                        .msgType(MsgTypeEnum.MSG_TYPE_TEXT.getValue())
                        .content(replyContent)
                        .build())
                .build();
        try {
            CreateMessageResp resp = httpClient.im().message().create(req);
            if (resp.getCode() != 0) {
                System.out.println(String.format("logId: %s, error response: \n%s",
                        resp.getRequestId(), Jsons.DEFAULT.toJson(resp.getError())));
                return false;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return true;
    }

    /**
     * 获取HTTP客户端（供其他组件使用）
     */
    public Client getHttpClient() {
        return httpClient;
    }
}