package org.example.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.example.backend.common.result.CodeEnum;
import org.example.backend.common.result.Result;
import org.example.backend.dto.ApiIdRequest;
import org.example.backend.dto.LoginRequest;
import org.example.backend.dto.RegisterRequest;
import org.example.backend.dto.ReviewCreateRequest;
import org.example.backend.dto.TaskCreateRequest;
import org.example.backend.dto.TaskQueryRequest;
import org.example.backend.entity.OrderStatus;
import org.example.backend.entity.TaskCategory;
import org.example.backend.entity.TaskStatus;
import org.example.backend.exception.BusinessException;
import org.example.backend.security.LoginUserContext;
import org.example.backend.service.NotificationService;
import org.example.backend.service.OrderService;
import org.example.backend.service.ReviewService;
import org.example.backend.service.TaskService;
import org.example.backend.service.UserService;
import org.example.backend.vo.CreditResponse;
import org.example.backend.vo.LoginResponse;
import org.example.backend.vo.NotificationResponse;
import org.example.backend.vo.OrderResponse;
import org.example.backend.vo.ReviewResponse;
import org.example.backend.vo.TaskResponse;
import org.example.backend.vo.UserResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiCompatController {

    private final UserService userService;
    private final TaskService taskService;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final NotificationService notificationService;

    public ApiCompatController(
            final UserService userService,
            final TaskService taskService,
            final OrderService orderService,
            final ReviewService reviewService,
            final NotificationService notificationService) {
        this.userService = userService;
        this.taskService = taskService;
        this.orderService = orderService;
        this.reviewService = reviewService;
        this.notificationService = notificationService;
    }

    @PostMapping("/user/register")
    public Result<UserResponse> register(@Valid @RequestBody final RegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @PostMapping("/user/login")
    public Result<LoginResponse> login(@Valid @RequestBody final LoginRequest request) {
        return Result.success(userService.login(request));
    }

    @GetMapping("/user/profile")
    public Result<UserResponse> profile() {
        return Result.success(userService.getProfile(LoginUserContext.getUserId()));
    }

    @GetMapping("/user/credit")
    public Result<CreditResponse> credit() {
        return Result.success(userService.getCredit(LoginUserContext.getUserId()));
    }

    @PostMapping("/task/publish")
    public Result<TaskResponse> publish(@Valid @RequestBody final TaskCreateRequest request) {
        return Result.success(taskService.createTask(LoginUserContext.getUserId(), request));
    }

    @GetMapping("/task/list")
    public Result<List<TaskResponse>> taskList(
            @RequestParam(required = false) final TaskCategory category,
            @RequestParam(required = false) final TaskStatus status,
            @RequestParam(required = false) final String keyword) {
        TaskQueryRequest request = new TaskQueryRequest();
        request.setCategory(category);
        request.setStatus(status);
        request.setKeyword(keyword);
        return Result.success(taskService.listTasks(request));
    }

    @GetMapping("/task/detail/{id}")
    public Result<TaskResponse> taskDetail(@PathVariable final Integer id) {
        return Result.success(taskService.getTask(id));
    }

    @PostMapping("/order/accept")
    public Result<OrderResponse> accept(
            @RequestBody(required = false) final ApiIdRequest body,
            @RequestParam(required = false) final Integer taskId) {
        Integer id = taskId != null ? taskId : body == null ? null : body.getTaskId();
        if (id == null) {
            throw new BusinessException(CodeEnum.BAD_REQUEST);
        }
        return Result.success(taskService.acceptTask(LoginUserContext.getUserId(), id));
    }

    @PostMapping("/order/complete")
    public Result<OrderResponse> complete(
            @RequestBody(required = false) final ApiIdRequest body,
            @RequestParam(required = false) final Integer orderId) {
        return Result.success(orderService.requestComplete(LoginUserContext.getUserId(), resolveOrderId(body, orderId)));
    }

    @PostMapping("/order/confirm")
    public Result<OrderResponse> confirm(
            @RequestBody(required = false) final ApiIdRequest body,
            @RequestParam(required = false) final Integer orderId) {
        return Result.success(orderService.confirmComplete(LoginUserContext.getUserId(), resolveOrderId(body, orderId)));
    }

    @GetMapping("/order/list")
    public Result<List<OrderResponse>> orderList(
            @RequestParam(required = false) final String role,
            @RequestParam(required = false) final OrderStatus status) {
        return Result.success(orderService.listOrders(LoginUserContext.getUserId(), role, status));
    }

    @PostMapping("/review/submit")
    public Result<ReviewResponse> review(@Valid @RequestBody final ReviewCreateRequest request) {
        return Result.success(reviewService.createReview(LoginUserContext.getUserId(), request));
    }

    @GetMapping("/notification/list")
    public Result<List<NotificationResponse>> notifications() {
        return Result.success(notificationService.list(LoginUserContext.getUserId()));
    }

    private Integer resolveOrderId(final ApiIdRequest body, final Integer orderId) {
        Integer id = orderId != null ? orderId : body == null ? null : body.getOrderId();
        if (id == null) {
            throw new BusinessException(CodeEnum.BAD_REQUEST);
        }
        return id;
    }
}
