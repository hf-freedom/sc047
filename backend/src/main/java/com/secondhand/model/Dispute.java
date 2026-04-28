package com.secondhand.model;

import com.secondhand.enums.DisputeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Dispute {
    private String id;
    private String orderId;
    private String initiatorId;
    private String reason;
    private String description;
    private List<String> evidence;
    private String sellerResponse;
    private String arbitrator;
    private String arbitrationResult;
    private BigDecimal refundAmount;
    private DisputeStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
}