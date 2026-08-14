package org.example.backend.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.example.backend.entity.Notification;
import org.example.backend.entity.NotificationType;
import org.example.backend.entity.User;
import org.example.backend.exception.BusinessException;
import org.example.backend.mapper.NotificationMapper;
import org.example.backend.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationMapper notificationMapper;

    @Test
    void createStoresUnreadNotification() {
        NotificationServiceImpl service = new NotificationServiceImpl(notificationMapper);

        service.create(10, NotificationType.TASK_ACCEPTED, "Task accepted", "content", 1);

        verify(notificationMapper).insert(any(Notification.class));
    }

    @Test
    void listReturnsUserNotifications() {
        NotificationServiceImpl service = new NotificationServiceImpl(notificationMapper);
        when(notificationMapper.findByUserId(10)).thenReturn(List.of(notification(1, 10, false)));

        var responses = service.list(10);

        assertEquals(1, responses.size());
        assertEquals(1, responses.get(0).getNotificationId());
        assertEquals(false, responses.get(0).getIsRead());
    }

    @Test
    void markReadRejectsOtherUsersNotification() {
        NotificationServiceImpl service = new NotificationServiceImpl(notificationMapper);
        when(notificationMapper.findById(1)).thenReturn(notification(1, 99, false));

        assertThrows(BusinessException.class, () -> service.markRead(10, 1));
    }

    @Test
    void markReadUpdatesOwnNotification() {
        NotificationServiceImpl service = new NotificationServiceImpl(notificationMapper);
        when(notificationMapper.findById(1)).thenReturn(notification(1, 10, false));

        service.markRead(10, 1);

        verify(notificationMapper).markRead(1);
    }

    @Test
    void markAllReadDelegatesToMapper() {
        NotificationServiceImpl service = new NotificationServiceImpl(notificationMapper);

        service.markAllRead(10);

        verify(notificationMapper).markAllRead(10);
    }

    private Notification notification(final Integer id, final Integer userId, final boolean read) {
        User receiver = new User();
        receiver.setUserId(userId);
        Notification notification = new Notification();
        notification.setNotificationId(id);
        notification.setReceiver(receiver);
        notification.setType(NotificationType.TASK_ACCEPTED);
        notification.setTitle("Task accepted");
        notification.setContent("content");
        notification.setRelatedId(1);
        notification.setIsRead(read);
        return notification;
    }
}
