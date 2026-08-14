package org.example.backend.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class Task {
    private Integer taskId;
    private String title;
    private String description;
    private TaskCategory category; // 任务分类
    private List<String> tags;     // 标签列表
    private String location;       // 任务地点
    private Date expectedTime;     // 期望完成时间
    private String reward;         // 任务报酬
    private TaskStatus status;     // 任务状态
    private Date createTime;       // 创建时间

    // 关联关系
    private User publisher;                // 发布者（多对一）
    private Order order;                   // 关联订单（一对一）
    private List<Attachment> attachments;  // 任务图片（一对多）

    // 无参构造
    public Task() {}

    // 发布任务用构造
    public Task(String title, String description, TaskCategory category, String location, Date expectedTime, String reward) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.expectedTime = expectedTime;
        this.reward = reward;
        this.status = TaskStatus.OPEN; // 默认待接单
        this.createTime = new Date();  // 默认当前时间
    }
}