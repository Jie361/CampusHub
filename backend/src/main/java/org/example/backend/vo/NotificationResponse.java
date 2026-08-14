package org.example.backend.vo;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.backend.entity.NotificationType;

@Data
@AllArgsConstructor
public class NotificationResponse {
    private Integer notificationId;
    private NotificationType type;
    private String title;
    private String content;
    private Integer relatedId;
    private Boolean isRead;
    private Date createTime;
}
