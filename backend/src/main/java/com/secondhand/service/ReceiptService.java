package com.secondhand.service;

import com.secondhand.dto.ConfirmReceiptRequest;
import com.secondhand.enums.FlowType;
import com.secondhand.enums.OrderStatus;
import com.secondhand.enums.StockStatus;
import com.secondhand.model.Order;
import com.secondhand.model.User;
import com.secondhand.storage.InMemoryStorage;
import com.secondhand.util.TimeUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ReceiptService {
    
    private final InMemoryStorage storage;
    private final OrderService orderService;
    private final ProductService productService;
    private final FlowService flowService;
    
    public ReceiptService(InMemoryStorage storage, OrderService orderService,
                          ProductService productService, FlowService flowService) {
        this.storage = storage;
        this.orderService = orderService;
        this.productService = productService;
        this.flowService = flowService;
    }
    
    public Order confirmReceipt(ConfirmReceiptRequest request) {
        if (storage.getReceiptIdempotency().containsKey(request.getConfirmationId())) {
            String existingOrderId = storage.getReceiptIdempotency().get(request.getConfirmationId());
            return orderService.getOrderById(existingOrderId);
        }
        
        Order order = orderService.getOrderById(request.getOrderId());
        
        if (order.getStatus() != OrderStatus.PENDING_RECEIPT) {
            throw new RuntimeException("Order is not in pending receipt status");
        }
        
        if (order.isReceiptConfirmed()) {
            return order;
        }
        
        completeReceipt(order);
        
        storage.getReceiptIdempotency().put(request.getConfirmationId(), order.getId());
        
        return order;
    }
    
    public void autoConfirmReceipt(Order order) {
        if (order.getStatus() != OrderStatus.PENDING_RECEIPT) {
            return;
        }
        
        if (order.isReceiptConfirmed()) {
            return;
        }
        
        if (order.getAutoConfirmDeadline() == null) {
            return;
        }
        
        if (!TimeUtils.isBeforeNow(order.getAutoConfirmDeadline())) {
            return;
        }
        
        completeReceipt(order);
    }
    
    private void completeReceipt(Order order) {
        BigDecimal settlementAmount = order.getGuaranteeAmount();
        if (settlementAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("No guarantee amount to settle");
        }
        
        User seller = storage.getUsers().get(order.getSellerId());
        if (seller == null) {
            throw new RuntimeException("Seller not found");
        }
        
        seller.setBalance(seller.getBalance().add(settlementAmount));
        
        order.setGuaranteeAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.COMPLETED);
        order.setReceiptConfirmed(true);
        order.setReceivedAt(TimeUtils.now());
        order.setUpdatedAt(TimeUtils.now());
        
        productService.updateProductStock(order.getProductId(), StockStatus.SOLD);
        
        flowService.recordFullTransaction(
                order.getId(),
                order.getBuyerId(),
                order.getSellerId(),
                null,
                FlowType.SETTLEMENT,
                FlowType.SETTLEMENT,
                settlementAmount,
                "Order completed - settlement to seller"
        );
    }
}