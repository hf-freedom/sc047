package com.secondhand.model;

import com.secondhand.enums.FlowType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformFlowRecord {
    private String id;
    private String orderId;
    private FlowType type;
    private BigDecimal amount;
    private String buyerId;
    private String sellerId;
    private String description;
    private LocalDateTime createdAt;
}