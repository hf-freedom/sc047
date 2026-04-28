package com.secondhand.storage;

import com.secondhand.model.*;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryStorage {
    
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, Product> products = new ConcurrentHashMap<>();
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, String> orderNoToId = new ConcurrentHashMap<>();
    private final Map<String, InspectionRecord> inspectionRecords = new ConcurrentHashMap<>();
    private final Map<String, Dispute> disputes = new ConcurrentHashMap<>();
    private final Map<String, FlowRecord> flowRecords = new ConcurrentHashMap<>();
    private final Map<String, PlatformFlowRecord> platformFlowRecords = new ConcurrentHashMap<>();
    
    private final Map<String, String> paymentIdempotency = new ConcurrentHashMap<>();
    private final Map<String, String> receiptIdempotency = new ConcurrentHashMap<>();
    private final Map<String, String> arbitrationIdempotency = new ConcurrentHashMap<>();
    
    public Map<String, User> getUsers() {
        return users;
    }
    
    public Map<String, Product> getProducts() {
        return products;
    }
    
    public Map<String, Order> getOrders() {
        return orders;
    }
    
    public Map<String, String> getOrderNoToId() {
        return orderNoToId;
    }
    
    public Map<String, InspectionRecord> getInspectionRecords() {
        return inspectionRecords;
    }
    
    public Map<String, Dispute> getDisputes() {
        return disputes;
    }
    
    public Map<String, FlowRecord> getFlowRecords() {
        return flowRecords;
    }
    
    public Map<String, PlatformFlowRecord> getPlatformFlowRecords() {
        return platformFlowRecords;
    }
    
    public Map<String, String> getPaymentIdempotency() {
        return paymentIdempotency;
    }
    
    public Map<String, String> getReceiptIdempotency() {
        return receiptIdempotency;
    }
    
    public Map<String, String> getArbitrationIdempotency() {
        return arbitrationIdempotency;
    }
}