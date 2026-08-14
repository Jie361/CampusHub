package org.example.backend.entity;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

import java.util.List;

@Data // 简化getter/setter，需引入lombok依赖
public class User {
    // 基础属性
    private Integer userId;
    private String phone;
    private String studentId;
    private String passwordHash; // 密码哈希值
    private String nickname;
    private String avatarUrl;
    private Integer creditScore; // 信用分
    private String creditLevel;  // 信用等级（由信用分计算）
    private UserRole role;       // 用户角色
    private JsonNode privacySettings; // 隐私设置（JSON格式）

    // 关联关系（一对多）
    private List<Task> publishedTasks;    // 发布的任务
    private List<Order> demandOrders;     // 作为需求方的订单
    private List<Order> providerOrders;   // 作为服务方的订单
    private List<Review> sentReviews;     // 发出的评价
    private List<Review> receivedReviews; // 收到的评价
    private List<Notification> notifications; // 接收的通知
    private List<Report> submittedReports; // 提交的举报

    // 无参构造
    public User() {}

    // 核心有参构造（注册用）
    public User(String phone, String studentId, String passwordHash) {
        this.phone = phone;
        this.studentId = studentId;
        this.passwordHash = passwordHash;
        this.role = UserRole.USER; // 默认普通用户
        this.creditScore = 100;    // 默认初始信用分
        this.creditLevel = "A";    // 默认初始信用等级
    }
}