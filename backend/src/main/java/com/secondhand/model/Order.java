package com.secondhand.model;

import com.secondhand.enums.OrderStatus;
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
public class Order {
    private String id;
    private String orderNo;
    private String productId;
    private String buyerId;
    private String sellerId;
    private BigDecimal amount;
    private BigDecimal guaranteeAmount;
    private OrderStatus status;
    private String logisticsNo;
    private String logisticsCompany;
    private LocalDateTime shippedAt;
    private LocalDateTime receivedAt;
    private LocalDateTime autoConfirmDeadline;
    private boolean paymentConfirmed;
    private boolean receiptConfirmed;
    private boolean arbitrationProcessed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}