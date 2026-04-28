package com.secondhand.model;

import com.secondhand.enums.InspectionStatus;
import com.secondhand.enums.ProductCondition;
import com.secondhand.enums.StockStatus;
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
public class Product {
    private String id;
    private String sellerId;
    private String title;
    private String description;
    private List<String> images;
    private BigDecimal price;
    private ProductCondition condition;
    private String brand;
    private String model;
    private String category;
    private boolean needInspection;
    private InspectionStatus inspectionStatus;
    private StockStatus stockStatus;
    private Integer quantity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean deleted;
}