package com.secondhand.dto;

import com.secondhand.enums.ProductCondition;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateProductRequest {
    @NotBlank(message = "Seller ID is required")
    private String sellerId;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    private List<String> images;
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;
    
    @NotNull(message = "Condition is required")
    private ProductCondition condition;
    
    private String brand;
    private String model;
    private String category;
    
    private boolean needInspection;
    
    private Integer quantity;
}