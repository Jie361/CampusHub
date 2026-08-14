package org.example.backend.service;

import java.util.List;
import org.example.backend.entity.NotificationType;
import org.example.backend.vo.NotificationResponse;

public interface NotificationService {

    void create(Integer userId, NotificationType type, String title, String content, Integer relatedId);

    List<NotificationResponse> list(Integer userId);

    void markRead(Integer userId, Integer notificationId);

    void markAllRead(Integer userId);
}
