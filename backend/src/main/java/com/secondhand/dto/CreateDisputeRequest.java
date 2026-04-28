package com.secondhand.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class CreateDisputeRequest {
    @NotBlank(message = "Order ID is required")
    private String orderId;
    
    @NotBlank(message = "Initiator ID is required")
    private String initiatorId;
    
    @NotBlank(message = "Reason is required")
    private String reason;
    
    private String description;
    private List<String> evidence;
}