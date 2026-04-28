package com.secondhand.service;

import com.secondhand.dto.ArbitrationRequest;
import com.secondhand.dto.CancelOrderRequest;
import com.secondhand.dto.CreateDisputeRequest;
import com.secondhand.enums.DisputeStatus;
import com.secondhand.enums.FlowType;
import com.secondhand.enums.OrderStatus;
import com.secondhand.enums.StockStatus;
import com.secondhand.model.Dispute;
import com.secondhand.model.Order;
import com.secondhand.model.User;
import com.secondhand.storage.InMemoryStorage;
import com.secondhand.util.IdGenerator;
import com.secondhand.util.TimeUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DisputeService {
    
    private final InMemoryStorage storage;
    private final OrderService orderService;
    private final ProductService productService;
    private final FlowService flowService;
    
    public DisputeService(InMemoryStorage storage, OrderService orderService,
                          ProductService productService, FlowService flowService) {
        this.storage = storage;
        this.orderService = orderService;
        this.productService = productService;
        this.flowService = flowService;
    }
    
    public Dispute createDispute(CreateDisputeRequest request) {
        Order order = orderService.getOrderById(request.getOrderId());
        
        if (order.getStatus() == OrderStatus.COMPLETED || 
            order.getStatus() == OrderStatus.CANCELLED ||
            order.getStatus() == OrderStatus.REFUNDED) {
            throw new RuntimeException("Cannot create dispute for this order status");
        }
        
        if (order.getStatus() == OrderStatus.IN_DISPUTE) {
            throw new RuntimeException("Dispute already exists for this order");
        }
        
        if (!request.getInitiatorId().equals(order.getBuyerId()) &&
            !request.getInitiatorId().equals(order.getSellerId())) {
            throw new RuntimeException("Only buyer or seller can initiate dispute");
        }
        
        Dispute existingDispute = storage.getDisputes().values().stream()
                .filter(d -> request.getOrderId().equals(d.getOrderId()))
                .findFirst()
                .orElse(null);
        
        if (existingDispute != null && existingDispute.getStatus() == DisputeStatus.PENDING) {
            throw new RuntimeException("Dispute already exists and is pending");
        }
        
        order.setStatus(OrderStatus.IN_DISPUTE);
        order.setUpdatedAt(TimeUtils.now());
        
        Dispute dispute = Dispute.builder()
                .id(IdGenerator.generateUUID())
                .orderId(request.getOrderId())
                .initiatorId(request.getInitiatorId())
                .reason(request.getReason())
                .description(request.getDescription())
                .evidence(request.getEvidence())
                .status(DisputeStatus.PENDING)
                .createdAt(TimeUtils.now())
                .updatedAt(TimeUtils.now())
                .build();
        
        storage.getDisputes().put(dispute.getId(), dispute);
        
        flowService.recordFullTransaction(
                order.getId(),
                order.getBuyerId(),
                order.getSellerId(),
                FlowType.FROZEN,
                FlowType.FROZEN,
                FlowType.FROZEN,
                order.getGuaranteeAmount(),
                "Dispute created - funds frozen"
        );
        
        return dispute;
    }
    
    public Dispute processArbitration(ArbitrationRequest request) {
        if (storage.getArbitrationIdempotency().containsKey(request.getArbitrationId())) {
            String existingDisputeId = storage.getArbitrationIdempotency().get(request.getArbitrationId());
            return storage.getDisputes().get(existingDisputeId);
        }
        
        Dispute dispute = storage.getDisputes().get(request.getDisputeId());
        if (dispute == null) {
            throw new RuntimeException("Dispute not found");
        }
        
        if (dispute.getStatus() != DisputeStatus.PENDING) {
            throw new RuntimeException("Dispute is not in pending status");
        }
        
        Order order = orderService.getOrderById(dispute.getOrderId());
        
        dispute.setArbitrator(request.getArbitrator());
        dispute.setArbitrationResult(request.getArbitrationResult());
        dispute.setResolvedAt(TimeUtils.now());
        dispute.setUpdatedAt(TimeUtils.now());
        
        BigDecimal refundAmount = request.getRefundAmount();
        if (refundAmount == null) {
            refundAmount = order.getGuaranteeAmount();
        }
        
        if (refundAmount.compareTo(order.getGuaranteeAmount()) > 0) {
            refundAmount = order.getGuaranteeAmount();
        }
        
        if ("BUYER".equalsIgnoreCase(request.getResolutionType())) {
            dispute.setStatus(DisputeStatus.RESOLVED_BUYER);
            dispute.setRefundAmount(refundAmount);
            processArbitrationRefund(order, refundAmount, "Arbitration ruled in buyer's favor");
        } else if ("SELLER".equalsIgnoreCase(request.getResolutionType())) {
            dispute.setStatus(DisputeStatus.RESOLVED_SELLER);
            processArbitrationSettlement(order, "Arbitration ruled in seller's favor");
        } else {
            throw new RuntimeException("Invalid resolution type: " + request.getResolutionType());
        }
        
        storage.getArbitrationIdempotency().put(request.getArbitrationId(), dispute.getId());
        
        return dispute;
    }
    
    private void processArbitrationRefund(Order order, BigDecimal refundAmount, String reason) {
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        
        User buyer = storage.getUsers().get(order.getBuyerId());
        if (buyer == null) {
            throw new RuntimeException("Buyer not found");
        }
        
        buyer.setBalance(buyer.getBalance().add(refundAmount));
        
        BigDecimal remainingGuarantee = order.getGuaranteeAmount().subtract(refundAmount);
        order.setGuaranteeAmount(remainingGuarantee);
        
        if (remainingGuarantee.compareTo(BigDecimal.ZERO) <= 0) {
            order.setStatus(OrderStatus.REFUNDED);
            productService.updateProductStock(order.getProductId(), StockStatus.IN_STOCK);
        }
        
        order.setArbitrationProcessed(true);
        order.setUpdatedAt(TimeUtils.now());
        
        flowService.recordFullTransaction(
                order.getId(),
                order.getBuyerId(),
                order.getSellerId(),
                FlowType.REFUND,
                FlowType.UNFROZEN,
                FlowType.REFUND,
                refundAmount,
                reason
        );
    }
    
    private void processArbitrationSettlement(Order order, String reason) {
        BigDecimal settlementAmount = order.getGuaranteeAmount();
        if (settlementAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        
        User seller = storage.getUsers().get(order.getSellerId());
        if (seller == null) {
            throw new RuntimeException("Seller not found");
        }
        
        seller.setBalance(seller.getBalance().add(settlementAmount));
        order.setGuaranteeAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.COMPLETED);
        order.setArbitrationProcessed(true);
        order.setReceiptConfirmed(true);
        order.setUpdatedAt(TimeUtils.now());
        
        productService.updateProductStock(order.getProductId(), StockStatus.SOLD);
        
        flowService.recordFullTransaction(
                order.getId(),
                order.getBuyerId(),
                order.getSellerId(),
                FlowType.UNFROZEN,
                FlowType.SETTLEMENT,
                FlowType.SETTLEMENT,
                settlementAmount,
                reason
        );
    }
    
    public Order cancelOrder(CancelOrderRequest request) {
        Order order = orderService.getOrderById(request.getOrderId());
        
        if (order.getStatus() != OrderStatus.PENDING_SHIPMENT) {
            throw new RuntimeException("Order cannot be cancelled in current status");
        }
        
        if (order.getGuaranteeAmount().compareTo(BigDecimal.ZERO) > 0) {
            User buyer = storage.getUsers().get(order.getBuyerId());
            if (buyer == null) {
                throw new RuntimeException("Buyer not found");
            }
            
            buyer.setBalance(buyer.getBalance().add(order.getGuaranteeAmount()));
            
            flowService.recordFullTransaction(
                    order.getId(),
                    order.getBuyerId(),
                    order.getSellerId(),
                    FlowType.REFUND,
                    null,
                    FlowType.REFUND,
                    order.getGuaranteeAmount(),
                    "Order cancelled by seller"
            );
        }
        
        order.setGuaranteeAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(TimeUtils.now());
        
        productService.updateProductStock(order.getProductId(), StockStatus.IN_STOCK);
        
        return order;
    }
    
    public Dispute getDisputeById(String disputeId) {
        return storage.getDisputes().get(disputeId);
    }
    
    public Dispute getDisputeByOrderId(String orderId) {
        return storage.getDisputes().values().stream()
                .filter(d -> orderId.equals(d.getOrderId()))
                .findFirst()
                .orElse(null);
    }
    
    public List<Dispute> getPendingDisputes() {
        return storage.getDisputes().values().stream()
                .filter(d -> d.getStatus() == DisputeStatus.PENDING)
                .sorted((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                .collect(Collectors.toList());
    }
}