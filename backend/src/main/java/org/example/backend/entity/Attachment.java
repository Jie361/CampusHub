package org.example.backend.entity;

import lombok.Data;

import java.util.Date;

@Data
public class Attachment {
    private Integer attachmentId;
    private String fileUrl;       // 文件URL
    private String fileType;      // 文件类型（如image/jpeg）
    private Date uploadTime;      // 上传时间

    // 关联关系（多对一，根据使用场景关联）
    private Task task;            // 关联任务
    private Order order;          // 关联订单
    private ChatMessage chatMessage; // 关联聊天消息
    private Review review;        // 关联评价

    // 无参构造
    public Attachment() {}

    // 上传文件用构造
    public Attachment(String fileUrl, String fileType) {
        this.fileUrl = fileUrl;
        this.fileType = fileType;
        this.uploadTime = new Date();
    }
}