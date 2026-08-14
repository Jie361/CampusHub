package org.example.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    private String phone;
    @NotBlank
    private String studentId;
    @NotBlank
    private String password;
    private String nickname;
}
