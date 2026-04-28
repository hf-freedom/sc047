package com.secondhand.service;

import com.secondhand.enums.FlowType;
import com.secondhand.enums.OrderStatus;
import com.secondhand.model.FlowRecord;
import com.secondhand.model.Order;
import com.secondhand.model.PlatformFlowRecord;
import com.secondhand.model.User;
import com.secondhand.storage.InMemoryStorage;
import com.secondhand.util.IdGenerator;
import com.secondhand.util.TimeUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlowService {
    
    private final InMemoryStorage storage;
    
    public FlowService(InMemoryStorage storage) {
        this.storage = storage;
    }
    
    public FlowRecord recordUserFlow(String userId, String orderId, FlowType type, 
                                       BigDecimal amount, String description, String relatedAccount) {
        User user = storage.getUsers().get(userId);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        
        BigDecimal balanceAfter = user.getBalance();
        
        FlowRecord flowRecord = FlowRecord.builder()
                .id(IdGenerator.generateUUID())
                .userId(userId)
                .orderId(orderId)
                .type(type)
                .amount(amount)
                .balanceAfter(balanceAfter)
                .description(description)
                .relatedAccount(relatedAccount)
                .createdAt(TimeUtils.now())
                .build();
        
        storage.getFlowRecords().put(flowRecord.getId(), flowRecord);
        return flowRecord;
    }
    
    public PlatformFlowRecord recordPlatformFlow(String orderId, FlowType type, 
                                                   BigDecimal amount, String buyerId, 
                                                   String sellerId, String description) {
        PlatformFlowRecord platformFlow = PlatformFlowRecord.builder()
                .id(IdGenerator.generateUUID())
                .orderId(orderId)
                .type(type)
                .amount(amount)
                .buyerId(buyerId)
                .sellerId(sellerId)
                .description(description)
                .createdAt(TimeUtils.now())
                .build();
        
        storage.getPlatformFlowRecords().put(platformFlow.getId(), platformFlow);
        return platformFlow;
    }
    
    public List<FlowRecord> getUserFlows(String userId) {
        return storage.getFlowRecords().values().stream()
                .filter(flow -> userId.equals(flow.getUserId()))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .collect(Collectors.toList());
    }
    
    public List<PlatformFlowRecord> getPlatformFlows() {
        return storage.getPlatformFlowRecords().values().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .collect(Collectors.toList());
    }
    
    public void recordFullTransaction(String orderId, String buyerId, String sellerId,
                                        FlowType buyerType, FlowType sellerType, FlowType platformType,
                                        BigDecimal amount, String description) {
        Order order = storage.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("Order not found");
        }
        
        User buyer = storage.getUsers().get(buyerId);
        if (buyer == null) {
            throw new RuntimeException("Buyer not found");
        }
        
        User seller = storage.getUsers().get(sellerId);
        if (seller == null) {
            throw new RuntimeException("Seller not found");
        }
        
        if (buyerType != null) {
            recordUserFlow(buyerId, orderId, buyerType, amount, 
                    "Buyer: " + description, sellerId);
        }
        
        if (sellerType != null) {
            recordUserFlow(sellerId, orderId, sellerType, amount, 
                    "Seller: " + description, buyerId);
        }
        
        if (platformType != null) {
            recordPlatformFlow(orderId, platformType, amount, buyerId, sellerId, description);
        }
    }
}