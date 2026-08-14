package org.example.backend.entity;

import lombok.Data;

import java.util.Date;

@Data
public class Report {
    private Integer reportId;
    private String targetType;    // 举报对象类型（如task/review/user）
    private Integer targetId;     // 举报对象ID
    private String reason;        // 举报理由
    private ReportStatus status;  // 举报状态
    private Date handleTime;      // 处理时间

    // 关联关系
    private User submitter;       // 提交者（多对一）
    private Admin handler;        // 处理管理员（多对一）

    // 无参构造
    public Report() {}

    // 提交举报用构造
    public Report(String targetType, Integer targetId, String reason, User submitter) {
        this.targetType = targetType;
        this.targetId = targetId;
        this.reason = reason;
        this.submitter = submitter;
        this.status = ReportStatus.PENDING; // 默认待处理
    }
}