package org.example.backend.dto;

import java.util.List;
import lombok.Data;

@Data
public class OrderCompleteRequest {
    private List<String> evidences;
}
