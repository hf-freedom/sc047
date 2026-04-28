package com.secondhand.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
public class CreateOrderRequest {
    @NotBlank(message = "Product ID is required")
    private String productId;
    
    @NotBlank(message = "Buyer ID is required")
    private String buyerId;
    
    private BigDecimal amount;
}