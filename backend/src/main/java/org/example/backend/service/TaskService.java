package org.example.backend.service;

import java.util.List;
import org.example.backend.dto.TaskCreateRequest;
import org.example.backend.dto.TaskQueryRequest;
import org.example.backend.vo.OrderResponse;
import org.example.backend.vo.TaskResponse;

public interface TaskService {

    TaskResponse createTask(Integer userId, TaskCreateRequest request);

    List<TaskResponse> listTasks(TaskQueryRequest request);

    TaskResponse getTask(Integer taskId);

    TaskResponse updateTask(Integer userId, Integer taskId, TaskCreateRequest request);

    void deleteTask(Integer userId, Integer taskId);

    OrderResponse acceptTask(Integer userId, Integer taskId);
}
