package com.secondhand.model;

import com.secondhand.enums.InspectionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InspectionRecord {
    private String id;
    private String orderId;
    private String productId;
    private InspectionStatus status;
    private String inspector;
    private String report;
    private List<String> inspectionImages;
    private String failedReason;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}