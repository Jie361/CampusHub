package org.example.backend.mapper;

import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.backend.entity.Order;
import org.example.backend.entity.OrderStatus;

@Mapper
public interface OrderMapper {

    int insert(Order order);

    Order findById(@Param("orderId") Integer orderId);

    Order findByTaskId(@Param("taskId") Integer taskId);

    List<Order> findByUserId(
            @Param("userId") Integer userId,
            @Param("role") String role,
            @Param("status") OrderStatus status);

    int updateStatus(@Param("orderId") Integer orderId, @Param("status") OrderStatus status);

    int updateCompletedAt(
            @Param("orderId") Integer orderId,
            @Param("status") OrderStatus status,
            @Param("completedAt") Date completedAt);
}
