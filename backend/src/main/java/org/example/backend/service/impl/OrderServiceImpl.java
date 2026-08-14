package org.example.backend.service.impl;

import java.util.Date;
import java.util.List;
import org.example.backend.common.result.CodeEnum;
import org.example.backend.entity.NotificationType;
import org.example.backend.entity.Order;
import org.example.backend.entity.OrderStatus;
import org.example.backend.entity.TaskStatus;
import org.example.backend.entity.UserRole;
import org.example.backend.exception.BusinessException;
import org.example.backend.mapper.OrderMapper;
import org.example.backend.mapper.TaskMapper;
import org.example.backend.security.LoginUserContext;
import org.example.backend.service.NotificationService;
import org.example.backend.service.OrderService;
import org.example.backend.util.ResponseConverter;
import org.example.backend.vo.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final TaskMapper taskMapper;
    private final NotificationService notificationService;

    public OrderServiceImpl(
            final OrderMapper orderMapper,
            final TaskMapper taskMapper,
            final NotificationService notificationService) {
        this.orderMapper = orderMapper;
        this.taskMapper = taskMapper;
        this.notificationService = notificationService;
    }

    @Override
    public List<OrderResponse> listOrders(final Integer userId, final String role, final OrderStatus status) {
        return orderMapper.findByUserId(userId, role, status).stream()
                .map(ResponseConverter::toOrderResponse)
                .toList();
    }

    @Override
    public OrderResponse getOrder(final Integer userId, final Integer orderId) {
        Order order = requireOrder(orderId);
        ensureParticipant(userId, order);
        return ResponseConverter.toOrderResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse requestComplete(final Integer userId, final Integer orderId) {
        Order order = requireOrder(orderId);
        if (!userId.equals(order.getProvider().getUserId())) {
            throw new BusinessException(CodeEnum.ORDER_NO_PERMISSION);
        }
        if (order.getStatus() != OrderStatus.ACCEPTED && order.getStatus() != OrderStatus.IN_PROGRESS) {
            throw new BusinessException(CodeEnum.ORDER_STATUS_INVALID);
        }
        orderMapper.updateStatus(orderId, OrderStatus.WAITING_CONFIRM);
        notificationService.create(
                order.getDemander().getUserId(),
                NotificationType.STATUS_CHANGED,
                "订单待确认",
                "任务「" + order.getTask().getTitle() + "」已申请完成，请确认。",
                orderId);
        // TODO: P5 can add 48h delayed auto-confirm with RabbitMQ.
        return ResponseConverter.toOrderResponse(orderMapper.findById(orderId));
    }

    @Override
    @Transactional
    public OrderResponse confirmComplete(final Integer userId, final Integer orderId) {
        Order order = requireOrder(orderId);
        if (!userId.equals(order.getDemander().getUserId())) {
            throw new BusinessException(CodeEnum.ORDER_NO_PERMISSION);
        }
        if (order.getStatus() != OrderStatus.WAITING_CONFIRM) {
            throw new BusinessException(CodeEnum.ORDER_STATUS_INVALID);
        }
        Date completedAt = new Date();
        orderMapper.updateCompletedAt(orderId, OrderStatus.FINISHED, completedAt);
        taskMapper.updateStatus(order.getTask().getTaskId(), TaskStatus.COMPLETED);
        notificationService.create(
                order.getProvider().getUserId(),
                NotificationType.STATUS_CHANGED,
                "订单已完成",
                "任务「" + order.getTask().getTitle() + "」已被确认完成。",
                orderId);
        return ResponseConverter.toOrderResponse(orderMapper.findById(orderId));
    }

    private Order requireOrder(final Integer orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new BusinessException(CodeEnum.ORDER_NOT_EXIST);
        }
        return order;
    }

    private void ensureParticipant(final Integer userId, final Order order) {
        LoginUserContext.LoginUser loginUser = LoginUserContext.get();
        boolean admin = loginUser != null && loginUser.role() == UserRole.ADMIN;
        boolean requester = userId.equals(order.getDemander().getUserId());
        boolean provider = userId.equals(order.getProvider().getUserId());
        if (!admin && !requester && !provider) {
            throw new BusinessException(CodeEnum.ORDER_NO_PERMISSION);
        }
    }
}
