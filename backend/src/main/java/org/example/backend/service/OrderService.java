package org.example.backend.service;

import java.util.List;
import org.example.backend.entity.OrderStatus;
import org.example.backend.vo.OrderResponse;

public interface OrderService {

    List<OrderResponse> listOrders(Integer userId, String role, OrderStatus status);

    OrderResponse getOrder(Integer userId, Integer orderId);

    OrderResponse requestComplete(Integer userId, Integer orderId);

    OrderResponse confirmComplete(Integer userId, Integer orderId);
}
