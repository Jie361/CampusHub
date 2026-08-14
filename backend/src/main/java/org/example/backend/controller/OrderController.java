package org.example.backend.controller;

import java.util.List;
import org.example.backend.common.result.Result;
import org.example.backend.entity.OrderStatus;
import org.example.backend.security.LoginUserContext;
import org.example.backend.service.OrderService;
import org.example.backend.vo.OrderResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(final OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public Result<List<OrderResponse>> list(
            @RequestParam(required = false) final String role,
            @RequestParam(required = false) final OrderStatus status) {
        return Result.success(orderService.listOrders(LoginUserContext.getUserId(), role, status));
    }

    @GetMapping("/{orderId}")
    public Result<OrderResponse> detail(@PathVariable final Integer orderId) {
        return Result.success(orderService.getOrder(LoginUserContext.getUserId(), orderId));
    }

    @PostMapping("/{orderId}/complete-request")
    public Result<OrderResponse> requestComplete(@PathVariable final Integer orderId) {
        return Result.success(orderService.requestComplete(LoginUserContext.getUserId(), orderId));
    }

    @PostMapping("/{orderId}/confirm")
    public Result<OrderResponse> confirm(@PathVariable final Integer orderId) {
        return Result.success(orderService.confirmComplete(LoginUserContext.getUserId(), orderId));
    }
}
