package org.example.backend.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.backend.entity.Task;
import org.example.backend.entity.TaskCategory;
import org.example.backend.entity.TaskStatus;

@Mapper
public interface TaskMapper {

    int insert(Task task);

    Task findById(@Param("taskId") Integer taskId);

    List<Task> listByCondition(
            @Param("category") TaskCategory category,
            @Param("status") TaskStatus status,
            @Param("keyword") String keyword);

    int updateStatus(@Param("taskId") Integer taskId, @Param("status") TaskStatus status);

    int updateTask(Task task);

    int softDelete(@Param("taskId") Integer taskId);
}
