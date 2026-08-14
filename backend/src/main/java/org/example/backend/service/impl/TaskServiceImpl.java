package org.example.backend.service.impl;

import java.util.Date;
import java.util.List;
import org.example.backend.common.result.CodeEnum;
import org.example.backend.dto.TaskCreateRequest;
import org.example.backend.dto.TaskQueryRequest;
import org.example.backend.entity.NotificationType;
import org.example.backend.entity.Order;
import org.example.backend.entity.OrderStatus;
import org.example.backend.entity.Task;
import org.example.backend.entity.TaskStatus;
import org.example.backend.entity.User;
import org.example.backend.exception.BusinessException;
import org.example.backend.mapper.OrderMapper;
import org.example.backend.mapper.TaskMapper;
import org.example.backend.mapper.UserMapper;
import org.example.backend.service.NotificationService;
import org.example.backend.service.TaskService;
import org.example.backend.util.ResponseConverter;
import org.example.backend.vo.OrderResponse;
import org.example.backend.vo.TaskResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskMapper taskMapper;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final NotificationService notificationService;

    public TaskServiceImpl(
            final TaskMapper taskMapper,
            final UserMapper userMapper,
            final OrderMapper orderMapper,
            final NotificationService notificationService) {
        this.taskMapper = taskMapper;
        this.userMapper = userMapper;
        this.orderMapper = orderMapper;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public TaskResponse createTask(final Integer userId, final TaskCreateRequest request) {
        User publisher = requireUser(userId);
        ensureGoodCredit(publisher);
        Task task = new Task();
        task.setPublisher(publisher);
        applyTaskFields(task, request);
        task.setStatus(TaskStatus.OPEN);
        taskMapper.insert(task);
        return getTask(task.getTaskId());
    }

    @Override
    public List<TaskResponse> listTasks(final TaskQueryRequest request) {
        return taskMapper.listByCondition(request.getCategory(), request.getStatus(), request.getKeyword()).stream()
                .map(ResponseConverter::toTaskResponse)
                .toList();
    }

    @Override
    public TaskResponse getTask(final Integer taskId) {
        return ResponseConverter.toTaskResponse(requireTask(taskId));
    }

    @Override
    @Transactional
    public TaskResponse updateTask(
            final Integer userId,
            final Integer taskId,
            final TaskCreateRequest request) {
        Task task = requireTask(taskId);
        if (!userId.equals(task.getPublisher().getUserId())) {
            throw new BusinessException(CodeEnum.FORBIDDEN);
        }
        if (task.getStatus() != TaskStatus.OPEN) {
            throw new BusinessException(CodeEnum.TASK_STATUS_INVALID);
        }
        applyTaskFields(task, request);
        taskMapper.updateTask(task);
        return getTask(taskId);
    }

    @Override
    @Transactional
    public void deleteTask(final Integer userId, final Integer taskId) {
        Task task = requireTask(taskId);
        if (!userId.equals(task.getPublisher().getUserId())) {
            throw new BusinessException(CodeEnum.FORBIDDEN);
        }
        if (task.getStatus() != TaskStatus.OPEN) {
            throw new BusinessException(CodeEnum.TASK_STATUS_INVALID);
        }
        taskMapper.softDelete(taskId);
    }

    @Override
    @Transactional
    public OrderResponse acceptTask(final Integer userId, final Integer taskId) {
        Task task = requireTask(taskId);
        User provider = requireUser(userId);
        ensureGoodCredit(provider);
        if (userId.equals(task.getPublisher().getUserId())) {
            throw new BusinessException(CodeEnum.NOT_SELF_TASK);
        }
        if (task.getStatus() != TaskStatus.OPEN) {
            throw new BusinessException(CodeEnum.TASK_ACCEPTED);
        }
        if (orderMapper.findByTaskId(taskId) != null) {
            throw new BusinessException(CodeEnum.TASK_ACCEPTED);
        }
        Order order = new Order();
        order.setTask(task);
        order.setDemander(task.getPublisher());
        order.setProvider(provider);
        order.setStatus(OrderStatus.ACCEPTED);
        order.setAcceptedAt(new Date());
        orderMapper.insert(order);
        taskMapper.updateStatus(taskId, TaskStatus.IN_PROGRESS);
        notificationService.create(
                task.getPublisher().getUserId(),
                NotificationType.TASK_ACCEPTED,
                "任务已被接单",
                "你的任务「" + task.getTitle() + "」已被 " + provider.getNickname() + " 接单。",
                order.getOrderId());
        return ResponseConverter.toOrderResponse(orderMapper.findById(order.getOrderId()));
    }

    private Task requireTask(final Integer taskId) {
        Task task = taskMapper.findById(taskId);
        if (task == null) {
            throw new BusinessException(CodeEnum.TASK_NOT_EXIST);
        }
        return task;
    }

    private User requireUser(final Integer userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(CodeEnum.NOT_FOUND.getCode(), "用户不存在");
        }
        return user;
    }

    private void ensureGoodCredit(final User user) {
        if (user.getCreditScore() != null && user.getCreditScore() < 60) {
            throw new BusinessException(CodeEnum.CREDIT_INSUFFICIENT);
        }
    }

    private void applyTaskFields(final Task task, final TaskCreateRequest request) {
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new BusinessException(CodeEnum.BAD_REQUEST);
        }
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setCategory(request.getCategory());
        task.setTags(request.getTags() == null ? List.of() : request.getTags());
        task.setLocation(request.getLocation());
        task.setExpectedTime(request.getExpectedTime());
        task.setReward(request.getReward());
    }
}
