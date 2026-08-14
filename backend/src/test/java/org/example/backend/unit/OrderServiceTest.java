package org.example.backend.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.example.backend.entity.Order;
import org.example.backend.entity.OrderStatus;
import org.example.backend.entity.Task;
import org.example.backend.entity.TaskStatus;
import org.example.backend.entity.User;
import org.example.backend.exception.BusinessException;
import org.example.backend.mapper.OrderMapper;
import org.example.backend.mapper.TaskMapper;
import org.example.backend.service.NotificationService;
import org.example.backend.service.impl.OrderServiceImpl;
import org.example.backend.vo.OrderResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderMapper orderMapper;
    @Mock
    private TaskMapper taskMapper;
    @Mock
    private NotificationService notificationService;

    @Test
    void onlyProviderCanRequestComplete() {
        OrderServiceImpl service = new OrderServiceImpl(orderMapper, taskMapper, notificationService);
        Order order = sampleOrder(OrderStatus.ACCEPTED);
        when(orderMapper.findById(1)).thenReturn(order);

        assertThrows(BusinessException.class, () -> service.requestComplete(10, 1));
    }

    @Test
    void providerCanRequestCompleteForAcceptedOrder() {
        OrderServiceImpl service = new OrderServiceImpl(orderMapper, taskMapper, notificationService);
        Order accepted = sampleOrder(OrderStatus.ACCEPTED);
        Order waiting = sampleOrder(OrderStatus.WAITING_CONFIRM);
        when(orderMapper.findById(1)).thenReturn(accepted, waiting);

        OrderResponse response = service.requestComplete(20, 1);

        assertEquals(OrderStatus.WAITING_CONFIRM, response.getStatus());
        verify(orderMapper).updateStatus(1, OrderStatus.WAITING_CONFIRM);
        verify(notificationService).create(any(), any(), any(), any(), any());
    }

    @Test
    void waitingConfirmRequiredBeforeConfirm() {
        OrderServiceImpl service = new OrderServiceImpl(orderMapper, taskMapper, notificationService);
        Order order = sampleOrder(OrderStatus.ACCEPTED);
        when(orderMapper.findById(1)).thenReturn(order);

        assertThrows(BusinessException.class, () -> service.confirmComplete(10, 1));
    }

    @Test
    void onlyDemanderCanConfirmComplete() {
        OrderServiceImpl service = new OrderServiceImpl(orderMapper, taskMapper, notificationService);
        Order order = sampleOrder(OrderStatus.WAITING_CONFIRM);
        when(orderMapper.findById(1)).thenReturn(order);

        assertThrows(BusinessException.class, () -> service.confirmComplete(20, 1));
    }

    @Test
    void demanderCanConfirmWaitingOrderAndCompleteTask() {
        OrderServiceImpl service = new OrderServiceImpl(orderMapper, taskMapper, notificationService);
        Order waiting = sampleOrder(OrderStatus.WAITING_CONFIRM);
        Order finished = sampleOrder(OrderStatus.FINISHED);
        when(orderMapper.findById(1)).thenReturn(waiting, finished);

        OrderResponse response = service.confirmComplete(10, 1);

        assertEquals(OrderStatus.FINISHED, response.getStatus());
        verify(orderMapper).updateCompletedAt(any(), any(), any());
        verify(taskMapper).updateStatus(100, TaskStatus.COMPLETED);
        verify(notificationService).create(any(), any(), any(), any(), any());
    }

    private Order sampleOrder(final OrderStatus status) {
        User requester = new User();
        requester.setUserId(10);
        requester.setNickname("Requester");
        User provider = new User();
        provider.setUserId(20);
        provider.setNickname("Provider");
        Task task = new Task();
        task.setTaskId(100);
        task.setTitle("Pickup package");
        Order order = new Order();
        order.setOrderId(1);
        order.setDemander(requester);
        order.setProvider(provider);
        order.setTask(task);
        order.setStatus(status);
        return order;
    }
}
