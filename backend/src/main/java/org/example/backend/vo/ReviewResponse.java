package org.example.backend.vo;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReviewResponse {
    private Integer reviewId;
    private Integer orderId;
    private String taskTitle;
    private Integer rating;
    private String comment;
    private UserResponse reviewer;
    private UserResponse targetUser;
    private Date createTime;
}
