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
public class FlowRecord {
    private String id;
    private String userId;
    private String orderId;
    private FlowType type;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String description;
    private String relatedAccount;
    private LocalDateTime createdAt;
}