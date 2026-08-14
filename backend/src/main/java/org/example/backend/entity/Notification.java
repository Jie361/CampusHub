package org.example.backend.entity;

import lombok.Data;

import java.util.Date;

@Data
public class Notification {
    private Integer notificationId;
    private NotificationType type; // 通知类型
    private String title;          // 通知标题
    private String content;        // 通知内容
    private Integer relatedId;     // 关联业务ID
    private Boolean isRead;        // 是否已读
    private Date createTime;       // 创建时间

    // 关联关系
    private User receiver;         // 接收用户（多对一）

    // 无参构造
    public Notification() {}

    // 发送通知用构造
    public Notification(NotificationType type, String content, User receiver) {
        this.type = type;
        this.content = content;
        this.receiver = receiver;
        this.isRead = false; // 默认未读
        this.createTime = new Date();
    }
}
