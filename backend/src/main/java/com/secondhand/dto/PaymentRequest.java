package com.secondhand.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PaymentRequest {
    @NotBlank(message = "Order ID is required")
    private String orderId;
    
    @NotBlank(message = "Payment ID is required for idempotency")
    private String paymentId;
}