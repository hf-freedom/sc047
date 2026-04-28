package com.secondhand.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class InspectionRequest {
    @NotBlank(message = "Order ID is required")
    private String orderId;
    
    @NotBlank(message = "Inspector is required")
    private String inspector;
    
    private boolean passed;
    private String report;
    private List<String> inspectionImages;
    private String failedReason;
}