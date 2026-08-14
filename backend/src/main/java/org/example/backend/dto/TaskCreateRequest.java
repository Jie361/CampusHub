package org.example.backend.dto;

import java.util.Date;
import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.backend.entity.TaskCategory;

@Data
public class TaskCreateRequest {
    @NotBlank
    private String title;
    private String description;
    @NotNull
    private TaskCategory category;
    private List<String> tags;
    private String location;
    private Date expectedTime;
    private String reward;
}
