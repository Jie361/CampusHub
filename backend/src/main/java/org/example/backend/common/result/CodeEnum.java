package org.example.backend.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CodeEnum {

    // ====================== HTTP 标准状态码 ======================
    SUCCESS(200, "success"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未认证/Token无效"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "状态冲突"),
    BUSINESS_ERROR(422, "业务逻辑错误"),
    SERVER_ERROR(500, "服务器内部错误"),

    // ====================== 业务错误码 ======================
    // 用户模块 100xx
    PHONE_EXIST(1001, "手机号已注册"),
    STUDENT_AUTH_FAIL(1002, "学号认证失败"),
    ACCOUNT_PASSWORD_ERROR(1003, "账号或密码错误"),
    TOKEN_EXPIRED(1004, "Token过期"),

    // 任务模块 200xx
    TASK_NOT_EXIST(2001, "任务不存在"),
    TASK_ACCEPTED(2002, "任务已被接单"),
    TASK_STATUS_INVALID(2003, "任务状态不允许此操作"),
    NOT_SELF_TASK(2004, "不能接自己发布的任务"),

    // 信用模块 300xx
    CREDIT_INSUFFICIENT(3001, "信用分不足（<60分）"),

    // 订单模块 400xx
    ORDER_NOT_EXIST(4001, "订单不存在"),
    ORDER_STATUS_INVALID(4002, "订单状态不允许此操作"),
    ORDER_NO_PERMISSION(4003, "无权查看此订单"),

    // 评价模块 500xx
    REVIEW_FAIL(5001, "评价失败"),
    REVIEW_EXIST(5002, "已评价过此订单"),

    // 文件模块 600xx
    FILE_UPLOAD_FAIL(6001, "文件上传失败");

    private final Integer code;
    private final String message;
}