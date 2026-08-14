package org.example.backend.entity;

public enum NotificationType {
    TASK_ACCEPTED,    // 任务被接单
    STATUS_CHANGED,   // 状态变更
    REVIEW_RECEIVED,  // 收到评价
    REPORT_RESULT     // 举报处理结果
}