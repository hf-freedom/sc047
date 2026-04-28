package com.secondhand.service;

import com.secondhand.enums.OrderStatus;
import com.secondhand.model.Order;
import com.secondhand.storage.InMemoryStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderScheduledTask {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderScheduledTask.class);
    
    private final InMemoryStorage storage;
    private final ReceiptService receiptService;
    
    public OrderScheduledTask(InMemoryStorage storage, ReceiptService receiptService) {
        this.storage = storage;
        this.receiptService = receiptService;
    }
    
    @Scheduled(fixedRate = 60000)
    public void checkAutoConfirmOrders() {
        logger.debug("Checking orders for auto-confirmation...");
        
        List<Order> pendingReceiptOrders = storage.getOrders().values().stream()
                .filter(order -> order.getStatus() == OrderStatus.PENDING_RECEIPT)
                .filter(order -> !order.isReceiptConfirmed())
                .collect(Collectors.toList());
        
        int confirmedCount = 0;
        for (Order order : pendingReceiptOrders) {
            try {
                receiptService.autoConfirmReceipt(order);
                if (order.isReceiptConfirmed()) {
                    confirmedCount++;
                    logger.info("Auto-confirmed order: {}", order.getOrderNo());
                }
            } catch (Exception e) {
                logger.error("Error processing auto-confirm for order: {}", order.getOrderNo(), e);
            }
        }
        
        if (confirmedCount > 0) {
            logger.info("Auto-confirmed {} orders", confirmedCount);
        }
    }
}