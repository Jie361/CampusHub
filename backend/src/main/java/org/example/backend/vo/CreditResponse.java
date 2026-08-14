package org.example.backend.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreditResponse {
    private Integer creditScore;
    private String creditLevel;
}
