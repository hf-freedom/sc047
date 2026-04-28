package com.secondhand.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class ArbitrationRequest {
    @NotBlank(message = "Dispute ID is required")
    private String disputeId;
    
    @NotBlank(message = "Arbitration ID is required for idempotency")
    private String arbitrationId;
    
    @NotBlank(message = "Arbitrator is required")
    private String arbitrator;
    
    @NotBlank(message = "Resolution type is required (BUYER or SELLER)")
    private String resolutionType;
    
    private BigDecimal refundAmount;
    private String arbitrationResult;
}