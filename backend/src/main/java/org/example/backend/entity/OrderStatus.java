package org.example.backend.entity;

public enum OrderStatus {
    ACCEPTED,          // 已接单
    IN_PROGRESS,       // 进行中
    WAITING_CONFIRM,   // 待确认
    FINISHED,          // 已完成
    CANCELLED          // 已取消
}