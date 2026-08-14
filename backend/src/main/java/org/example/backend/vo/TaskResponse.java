package org.example.backend.vo;

import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.backend.entity.TaskCategory;
import org.example.backend.entity.TaskStatus;

@Data
@AllArgsConstructor
public class TaskResponse {
    private Integer taskId;
    private String title;
    private String description;
    private TaskCategory category;
    private List<String> tags;
    private String location;
    private Date expectedTime;
    private String reward;
    private TaskStatus status;
    private Date createTime;
    private UserResponse publisher;
}
