package org.example.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.example.backend.common.result.Result;
import org.example.backend.dto.TaskCreateRequest;
import org.example.backend.dto.TaskQueryRequest;
import org.example.backend.entity.TaskCategory;
import org.example.backend.entity.TaskStatus;
import org.example.backend.security.LoginUserContext;
import org.example.backend.service.TaskService;
import org.example.backend.vo.OrderResponse;
import org.example.backend.vo.TaskResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(final TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public Result<TaskResponse> create(@Valid @RequestBody final TaskCreateRequest request) {
        return Result.success(taskService.createTask(LoginUserContext.getUserId(), request));
    }

    @GetMapping
    public Result<List<TaskResponse>> list(
            @RequestParam(required = false) final TaskCategory category,
            @RequestParam(required = false) final TaskStatus status,
            @RequestParam(required = false) final String keyword) {
        TaskQueryRequest request = new TaskQueryRequest();
        request.setCategory(category);
        request.setStatus(status);
        request.setKeyword(keyword);
        return Result.success(taskService.listTasks(request));
    }

    @GetMapping("/{taskId}")
    public Result<TaskResponse> detail(@PathVariable final Integer taskId) {
        return Result.success(taskService.getTask(taskId));
    }

    @PutMapping("/{taskId}")
    public Result<TaskResponse> update(
            @PathVariable final Integer taskId,
            @Valid @RequestBody final TaskCreateRequest request) {
        return Result.success(taskService.updateTask(LoginUserContext.getUserId(), taskId, request));
    }

    @DeleteMapping("/{taskId}")
    public Result<Void> delete(@PathVariable final Integer taskId) {
        taskService.deleteTask(LoginUserContext.getUserId(), taskId);
        return Result.success();
    }

    @PostMapping("/{taskId}/accept")
    public Result<OrderResponse> accept(@PathVariable final Integer taskId) {
        return Result.success(taskService.acceptTask(LoginUserContext.getUserId(), taskId));
    }
}
