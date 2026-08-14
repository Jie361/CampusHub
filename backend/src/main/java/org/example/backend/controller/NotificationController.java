package org.example.backend.controller;

import java.util.List;
import org.example.backend.common.result.Result;
import org.example.backend.security.LoginUserContext;
import org.example.backend.service.NotificationService;
import org.example.backend.vo.NotificationResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(final NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public Result<List<NotificationResponse>> list() {
        return Result.success(notificationService.list(LoginUserContext.getUserId()));
    }

    @PostMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable final Integer id) {
        notificationService.markRead(LoginUserContext.getUserId(), id);
        return Result.success();
    }

    @PostMapping("/read-all")
    public Result<Void> markAllRead() {
        notificationService.markAllRead(LoginUserContext.getUserId());
        return Result.success();
    }
}
