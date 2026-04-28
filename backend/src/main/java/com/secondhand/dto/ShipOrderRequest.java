package com.secondhand.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ShipOrderRequest {
    @NotBlank(message = "Order ID is required")
    private String orderId;
    
    @NotBlank(message = "Logistics company is required")
    private String logisticsCompany;
    
    @NotBlank(message = "Logistics number is required")
    private String logisticsNo;
}