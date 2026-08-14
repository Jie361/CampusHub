package org.example.backend.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.backend.entity.Notification;

@Mapper
public interface NotificationMapper {

    int insert(Notification notification);

    Notification findById(@Param("notificationId") Integer notificationId);

    List<Notification> findByUserId(@Param("userId") Integer userId);

    int markRead(@Param("notificationId") Integer notificationId);

    int markAllRead(@Param("userId") Integer userId);
}
