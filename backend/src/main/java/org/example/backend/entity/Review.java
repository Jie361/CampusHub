package org.example.backend.entity;

import lombok.Data;

import java.util.Date;

@Data
public class Review {
    private Integer reviewId;
    private Integer rating;       // 评分（如1-5星）
    private String comment;       // 评价内容
    private Date createTime;      // 评价时间

    // 关联关系
    private User sender;          // 评价发出者（多对一）
    private User receiver;        // 评价接收者（多对一）
    private Order order;          // 关联订单（多对一）
    private Attachment evidence;  // 评价凭证（一对一，可选）

    // 无参构造
    public Review() {}

    // 提交评价用构造
    public Review(Integer rating, String comment, User sender, User receiver, Order order) {
        this.rating = rating;
        this.comment = comment;
        this.sender = sender;
        this.receiver = receiver;
        this.order = order;
        this.createTime = new Date();
    }
}