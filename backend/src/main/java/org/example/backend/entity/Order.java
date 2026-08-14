package org.example.backend.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class Order {
    private Integer orderId;
    private Date acceptedAt;        // 接单时间
    private Date completedAt;       // 完成时间
    private Date confirmDeadline;   // 确认截止时间
    private OrderStatus status;     // 订单状态

    // 关联关系
    private User demander;                // 需求方（多对一）
    private User provider;               // 服务方（多对一）
    private Task task;                   // 关联任务（多对一）
    private List<Review> reviews;        // 双向评价（最多2条）
    private List<Attachment> evidences;  // 完成凭证（一对多）
    private List<ChatMessage> chatMessages; // 私聊记录（一对多）

    // 无参构造
    public Order() {}

    // 接单用构造
    public Order(User demander, User provider, Task task) {
        this.demander = demander;
        this.provider = provider;
        this.task = task;
        this.acceptedAt = new Date();
        this.status = OrderStatus.ACCEPTED;
    }
}