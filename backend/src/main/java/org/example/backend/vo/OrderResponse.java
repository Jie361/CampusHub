package org.example.backend.vo;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.backend.entity.OrderStatus;

@Data
@AllArgsConstructor
public class OrderResponse {
    private Integer orderId;
    private OrderStatus status;
    private Date acceptedAt;
    private Date completedAt;
    private Date confirmDeadline;
    private TaskResponse task;
    private UserResponse requester;
    private UserResponse provider;
}
