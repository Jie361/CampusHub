package org.example.backend.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ChatMessage {
    private Integer messageId;
    private String content;       // 消息内容
    private String messageType;   // 消息类型（text/image）
    private Date sendTime;        // 发送时间

    // 关联关系
    private Order order;                  // 关联订单（多对一）
    private List<Attachment> attachments; // 聊天图片（一对多）

    // 无参构造
    public ChatMessage() {}

    // 发送消息用构造
    public ChatMessage(String content, String messageType, Order order) {
        this.content = content;
        this.messageType = messageType;
        this.order = order;
        this.sendTime = new Date();
    }
}