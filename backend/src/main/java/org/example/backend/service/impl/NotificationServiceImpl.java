package org.example.backend.service.impl;

import java.util.List;
import org.example.backend.common.result.CodeEnum;
import org.example.backend.entity.Notification;
import org.example.backend.entity.NotificationType;
import org.example.backend.entity.User;
import org.example.backend.exception.BusinessException;
import org.example.backend.mapper.NotificationMapper;
import org.example.backend.service.NotificationService;
import org.example.backend.util.ResponseConverter;
import org.example.backend.vo.NotificationResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    public NotificationServiceImpl(final NotificationMapper notificationMapper) {
        this.notificationMapper = notificationMapper;
    }

    @Override
    @Transactional
    public void create(
            final Integer userId,
            final NotificationType type,
            final String title,
            final String content,
            final Integer relatedId) {
        User receiver = new User();
        receiver.setUserId(userId);
        Notification notification = new Notification();
        notification.setReceiver(receiver);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(relatedId);
        notification.setIsRead(false);
        notificationMapper.insert(notification);
    }

    @Override
    public List<NotificationResponse> list(final Integer userId) {
        return notificationMapper.findByUserId(userId).stream()
                .map(ResponseConverter::toNotificationResponse)
                .toList();
    }

    @Override
    @Transactional
    public void markRead(final Integer userId, final Integer notificationId) {
        Notification notification = notificationMapper.findById(notificationId);
        if (notification == null) {
            throw new BusinessException(CodeEnum.NOT_FOUND.getCode(), "通知不存在");
        }
        if (notification.getReceiver() == null || !userId.equals(notification.getReceiver().getUserId())) {
            throw new BusinessException(CodeEnum.FORBIDDEN);
        }
        notificationMapper.markRead(notificationId);
    }

    @Override
    @Transactional
    public void markAllRead(final Integer userId) {
        notificationMapper.markAllRead(userId);
    }
}
