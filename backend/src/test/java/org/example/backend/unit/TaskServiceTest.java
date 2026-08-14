package org.example.backend.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.example.backend.dto.TaskCreateRequest;
import org.example.backend.entity.Order;
import org.example.backend.entity.OrderStatus;
import org.example.backend.entity.Task;
import org.example.backend.entity.TaskCategory;
import org.example.backend.entity.TaskStatus;
import org.example.backend.entity.User;
import org.example.backend.exception.BusinessException;
import org.example.backend.mapper.OrderMapper;
import org.example.backend.mapper.TaskMapper;
import org.example.backend.mapper.UserMapper;
import org.example.backend.service.NotificationService;
import org.example.backend.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskMapper taskMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private NotificationService notificationService;

    @Test
    void createTaskRejectsBlankTitle() {
        TaskServiceImpl service = service();
        when(userMapper.findById(10)).thenReturn(sampleUser(10));
        TaskCreateRequest request = taskRequest();
        request.setTitle(" ");

        assertThrows(BusinessException.class, () -> service.createTask(10, request));
    }

    @Test
    void lowCreditUserCannotCreateTask() {
        TaskServiceImpl service = service();
        User user = sampleUser(10);
        user.setCreditScore(59);
        when(userMapper.findById(10)).thenReturn(user);

        assertThrows(BusinessException.class, () -> service.createTask(10, taskRequest()));
    }

    @Test
    void createTaskUsesOpenStatusAndReturnsSavedTask() {
        TaskServiceImpl service = service();
        User publisher = sampleUser(10);
        when(userMapper.findById(10)).thenReturn(publisher);
        doAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setTaskId(7);
            return 1;
        }).when(taskMapper).insert(any(Task.class));
        when(taskMapper.findById(7)).thenAnswer(invocation -> {
            Task task = sampleTask();
            task.setTaskId(7);
            task.setPublisher(publisher);
            return task;
        });

        var response = service.createTask(10, taskRequest());

        assertEquals(7, response.getTaskId());
        assertEquals(TaskStatus.OPEN, response.getStatus());
        verify(taskMapper).insert(any(Task.class));
    }

    @Test
    void publisherCannotAcceptOwnTask() {
        TaskServiceImpl service = service();
        when(taskMapper.findById(1)).thenReturn(sampleTask());
        when(userMapper.findById(10)).thenReturn(sampleUser(10));

        assertThrows(BusinessException.class, () -> service.acceptTask(10, 1));
    }

    @Test
    void duplicateAcceptIsBlocked() {
        TaskServiceImpl service = service();
        when(taskMapper.findById(1)).thenReturn(sampleTask());
        when(userMapper.findById(20)).thenReturn(sampleUser(20));
        when(orderMapper.findByTaskId(1)).thenReturn(new Order());

        assertThrows(BusinessException.class, () -> service.acceptTask(20, 1));
    }

    @Test
    void acceptedTaskCannotBeAcceptedAgain() {
        TaskServiceImpl service = service();
        Task task = sampleTask();
        task.setStatus(TaskStatus.IN_PROGRESS);
        when(taskMapper.findById(1)).thenReturn(task);
        when(userMapper.findById(20)).thenReturn(sampleUser(20));

        assertThrows(BusinessException.class, () -> service.acceptTask(20, 1));
    }

    @Test
    void acceptingOpenTaskCreatesOrderAndNotification() {
        TaskServiceImpl service = service();
        Task task = sampleTask();
        User provider = sampleUser(20);
        when(taskMapper.findById(1)).thenReturn(task);
        when(userMapper.findById(20)).thenReturn(provider);
        when(orderMapper.findByTaskId(1)).thenReturn(null);
        doAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setOrderId(5);
            return 1;
        }).when(orderMapper).insert(any(Order.class));
        when(orderMapper.findById(5)).thenReturn(sampleOrder(task, provider));

        var response = service.acceptTask(20, 1);

        assertEquals(5, response.getOrderId());
        assertEquals(OrderStatus.ACCEPTED, response.getStatus());
        verify(taskMapper).updateStatus(1, TaskStatus.IN_PROGRESS);
        verify(notificationService).create(eq(10), any(), any(), any(), eq(5));
    }

    private TaskServiceImpl service() {
        return new TaskServiceImpl(taskMapper, userMapper, orderMapper, notificationService);
    }

    private Task sampleTask() {
        User publisher = sampleUser(10);
        Task task = new Task();
        task.setTaskId(1);
        task.setTitle("Express pickup");
        task.setCategory(TaskCategory.EXPRESS);
        task.setStatus(TaskStatus.OPEN);
        task.setPublisher(publisher);
        task.setReward("10");
        return task;
    }

    private User sampleUser(final Integer userId) {
        User user = new User();
        user.setUserId(userId);
        user.setNickname("User" + userId);
        user.setCreditScore(100);
        return user;
    }

    private TaskCreateRequest taskRequest() {
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("Express pickup");
        request.setDescription("Small parcel");
        request.setCategory(TaskCategory.EXPRESS);
        request.setLocation("Building 3");
        request.setReward("10");
        return request;
    }

    private Order sampleOrder(final Task task, final User provider) {
        Order order = new Order();
        order.setOrderId(5);
        order.setTask(task);
        order.setDemander(task.getPublisher());
        order.setProvider(provider);
        order.setStatus(OrderStatus.ACCEPTED);
        return order;
    }
}
