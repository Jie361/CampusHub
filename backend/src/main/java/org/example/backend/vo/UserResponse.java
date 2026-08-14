package org.example.backend.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponse {
    private Integer userId;
    private String studentId;
    private String phone;
    private String nickname;
    private String avatarUrl;
    private Integer creditScore;
    private String creditLevel;
    private String role;
}
