package org.example.backend.entity;

public enum TaskStatus {
    OPEN,               // 待接单
    IN_PROGRESS,        // 进行中
    PENDING_CONFIRM,    // 待确认完成
    COMPLETED,          // 已完成
    FAILED              // 已失败
}
