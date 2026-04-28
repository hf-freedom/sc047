package com.secondhand.service;

import com.secondhand.dto.CreateOrderRequest;
import com.secondhand.dto.PaymentRequest;
import com.secondhand.enums.FlowType;
import com.secondhand.enums.InspectionStatus;
import com.secondhand.enums.OrderStatus;
import com.secondhand.enums.StockStatus;
import com.secondhand.model.Order;
import com.secondhand.model.Product;
import com.secondhand.model.User;
import com.secondhand.storage.InMemoryStorage;
import com.secondhand.util.IdGenerator;
import com.secondhand.util.TimeUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    
    private final InMemoryStorage storage;
    private final FlowService flowService;
    private final ProductService productService;
    
    public OrderService(InMemoryStorage storage, FlowService flowService, ProductService productService) {
        this.storage = storage;
        this.flowService = flowService;
        this.productService = productService;
    }
    
    public Order createOrder(CreateOrderRequest request) {
        Product product = productService.getProductById(request.getProductId());
        if (product.getStockStatus() != StockStatus.IN_STOCK) {
            throw new RuntimeException("Product is not available for purchase");
        }
        
        BigDecimal amount = product.getPrice();
        
        User buyer = storage.getUsers().get(request.getBuyerId());
        if (buyer == null) {
            throw new RuntimeException("Buyer not found with ID: " + request.getBuyerId());
        }
        
        String orderId = IdGenerator.generateUUID();
        String orderNo = IdGenerator.generateOrderNo();
        
        Order order = Order.builder()
                .id(orderId)
                .orderNo(orderNo)
                .productId(request.getProductId())
                .buyerId(request.getBuyerId())
                .sellerId(product.getSellerId())
                .amount(amount)
                .guaranteeAmount(BigDecimal.ZERO)
                .status(OrderStatus.PENDING_PAYMENT)
                .paymentConfirmed(false)
                .receiptConfirmed(false)
                .arbitrationProcessed(false)
                .createdAt(TimeUtils.now())
                .updatedAt(TimeUtils.now())
                .build();
        
        storage.getOrders().put(orderId, order);
        storage.getOrderNoToId().put(orderNo, orderId);
        
        productService.updateProductStock(request.getProductId(), StockStatus.RESERVED);
        
        return order;
    }
    
    public Order payOrder(PaymentRequest request) {
        if (storage.getPaymentIdempotency().containsKey(request.getPaymentId())) {
            String existingOrderId = storage.getPaymentIdempotency().get(request.getPaymentId());
            return storage.getOrders().get(existingOrderId);
        }
        
        Order order = getOrderById(request.getOrderId());
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new RuntimeException("Order is not in pending payment status");
        }
        
        User buyer = storage.getUsers().get(order.getBuyerId());
        if (buyer == null) {
            throw new RuntimeException("Buyer not found");
        }
        
        if (buyer.getBalance().compareTo(order.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }
        
        buyer.setBalance(buyer.getBalance().subtract(order.getAmount()));
        
        order.setGuaranteeAmount(order.getAmount());
        order.setPaymentConfirmed(true);
        order.setStatus(OrderStatus.PENDING_SHIPMENT);
        order.setUpdatedAt(TimeUtils.now());
        
        storage.getPaymentIdempotency().put(request.getPaymentId(), order.getId());
        
        flowService.recordFullTransaction(
                order.getId(),
                order.getBuyerId(),
                order.getSellerId(),
                FlowType.TRANSFER_OUT,
                null,
                FlowType.DEPOSIT,
                order.getAmount(),
                "Payment deposited to platform guarantee account"
        );
        
        return order;
    }
    
    public Order getOrderById(String orderId) {
        Order order = storage.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("Order not found");
        }
        return order;
    }
    
    public Order getOrderByOrderNo(String orderNo) {
        String orderId = storage.getOrderNoToId().get(orderNo);
        if (orderId == null) {
            throw new RuntimeException("Order not found");
        }
        return getOrderById(orderId);
    }
    
    public List<Order> getBuyerOrders(String buyerId) {
        return storage.getOrders().values().stream()
                .filter(order -> buyerId.equals(order.getBuyerId()))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .collect(Collectors.toList());
    }
    
    public List<Order> getSellerOrders(String sellerId) {
        return storage.getOrders().values().stream()
                .filter(order -> sellerId.equals(order.getSellerId()))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .collect(Collectors.toList());
    }
    
    public void updateOrderStatus(String orderId, OrderStatus status) {
        Order order = getOrderById(orderId);
        order.setStatus(status);
        order.setUpdatedAt(TimeUtils.now());
    }
}