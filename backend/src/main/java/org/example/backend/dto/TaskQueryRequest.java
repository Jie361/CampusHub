package org.example.backend.dto;

import lombok.Data;
import org.example.backend.entity.TaskCategory;
import org.example.backend.entity.TaskStatus;

@Data
public class TaskQueryRequest {
    private TaskCategory category;
    private TaskStatus status;
    private String keyword;
}
