package com.secondhand.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ConfirmReceiptRequest {
    @NotBlank(message = "Order ID is required")
    private String orderId;
    
    @NotBlank(message = "Confirmation ID is required for idempotency")
    private String confirmationId;
}