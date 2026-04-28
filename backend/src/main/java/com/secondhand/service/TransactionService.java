package com.secondhand.service;

import com.secondhand.dto.InspectionRequest;
import com.secondhand.dto.ShipOrderRequest;
import com.secondhand.enums.FlowType;
import com.secondhand.enums.InspectionStatus;
import com.secondhand.enums.OrderStatus;
import com.secondhand.enums.StockStatus;
import com.secondhand.model.InspectionRecord;
import com.secondhand.model.Order;
import com.secondhand.model.Product;
import com.secondhand.model.User;
import com.secondhand.storage.InMemoryStorage;
import com.secondhand.util.IdGenerator;
import com.secondhand.util.TimeUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class TransactionService {
    
    private final InMemoryStorage storage;
    private final OrderService orderService;
    private final ProductService productService;
    private final FlowService flowService;
    
    public TransactionService(InMemoryStorage storage, OrderService orderService, 
                              ProductService productService, FlowService flowService) {
        this.storage = storage;
        this.orderService = orderService;
        this.productService = productService;
        this.flowService = flowService;
    }
    
    public Order shipOrder(ShipOrderRequest request) {
        Order order = orderService.getOrderById(request.getOrderId());
        
        if (order.getStatus() != OrderStatus.PENDING_SHIPMENT) {
            throw new RuntimeException("Order is not in pending shipment status");
        }
        
        Product product = productService.getProductById(order.getProductId());
        
        order.setLogisticsCompany(request.getLogisticsCompany());
        order.setLogisticsNo(request.getLogisticsNo());
        order.setShippedAt(TimeUtils.now());
        
        if (product.isNeedInspection()) {
            order.setStatus(OrderStatus.PENDING_INSPECTION);
            productService.updateInspectionStatus(order.getProductId(), InspectionStatus.IN_PROGRESS);
            
            InspectionRecord inspectionRecord = InspectionRecord.builder()
                    .id(IdGenerator.generateUUID())
                    .orderId(order.getId())
                    .productId(order.getProductId())
                    .status(InspectionStatus.IN_PROGRESS)
                    .startedAt(TimeUtils.now())
                    .createdAt(TimeUtils.now())
                    .updatedAt(TimeUtils.now())
                    .build();
            
            storage.getInspectionRecords().put(inspectionRecord.getId(), inspectionRecord);
        } else {
            order.setStatus(OrderStatus.PENDING_RECEIPT);
            order.setAutoConfirmDeadline(TimeUtils.addDays(TimeUtils.now(), 7));
        }
        
        order.setUpdatedAt(TimeUtils.now());
        
        return order;
    }
    
    public InspectionRecord processInspection(InspectionRequest request) {
        Order order = orderService.getOrderById(request.getOrderId());
        
        if (order.getStatus() != OrderStatus.PENDING_INSPECTION) {
            throw new RuntimeException("Order is not in pending inspection status");
        }
        
        InspectionRecord inspectionRecord = storage.getInspectionRecords().values().stream()
                .filter(r -> request.getOrderId().equals(r.getOrderId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Inspection record not found"));
        
        inspectionRecord.setInspector(request.getInspector());
        inspectionRecord.setReport(request.getReport());
        inspectionRecord.setInspectionImages(request.getInspectionImages());
        inspectionRecord.setFailedReason(request.getFailedReason());
        inspectionRecord.setCompletedAt(TimeUtils.now());
        inspectionRecord.setUpdatedAt(TimeUtils.now());
        
        if (request.isPassed()) {
            inspectionRecord.setStatus(InspectionStatus.PASSED);
            order.setStatus(OrderStatus.PENDING_RECEIPT);
            order.setAutoConfirmDeadline(TimeUtils.addDays(TimeUtils.now(), 7));
            productService.updateInspectionStatus(order.getProductId(), InspectionStatus.PASSED);
        } else {
            inspectionRecord.setStatus(InspectionStatus.FAILED);
            order.setStatus(OrderStatus.INSPECTION_FAILED);
            productService.updateInspectionStatus(order.getProductId(), InspectionStatus.FAILED);
            
            processRefund(order, "Inspection failed");
        }
        
        order.setUpdatedAt(TimeUtils.now());
        
        return inspectionRecord;
    }
    
    public void processRefund(Order order, String reason) {
        BigDecimal refundAmount = order.getGuaranteeAmount();
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        
        User buyer = storage.getUsers().get(order.getBuyerId());
        if (buyer == null) {
            throw new RuntimeException("Buyer not found");
        }
        
        buyer.setBalance(buyer.getBalance().add(refundAmount));
        order.setGuaranteeAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.REFUNDED);
        order.setUpdatedAt(TimeUtils.now());
        
        productService.updateProductStock(order.getProductId(), StockStatus.IN_STOCK);
        
        flowService.recordFullTransaction(
                order.getId(),
                order.getBuyerId(),
                order.getSellerId(),
                FlowType.REFUND,
                null,
                FlowType.REFUND,
                refundAmount,
                "Refund: " + reason
        );
    }
}