package com.secondhand.controller;

import com.secondhand.dto.*;
import com.secondhand.model.*;
import com.secondhand.service.*;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {
    
    private final ProductService productService;
    private final OrderService orderService;
    private final TransactionService transactionService;
    private final ReceiptService receiptService;
    private final DisputeService disputeService;
    private final FlowService flowService;
    
    public ApiController(ProductService productService, OrderService orderService,
                         TransactionService transactionService, ReceiptService receiptService,
                         DisputeService disputeService, FlowService flowService) {
        this.productService = productService;
        this.orderService = orderService;
        this.transactionService = transactionService;
        this.receiptService = receiptService;
        this.disputeService = disputeService;
        this.flowService = flowService;
    }
    
    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.success("OK");
    }
    
    @GetMapping("/products")
    public ApiResponse<List<Product>> getProducts() {
        return ApiResponse.success(productService.getProductList());
    }
    
    @GetMapping("/products/{productId}")
    public ApiResponse<Product> getProduct(@PathVariable String productId) {
        return ApiResponse.success(productService.getProductById(productId));
    }
    
    @PostMapping("/products")
    public ApiResponse<Product> createProduct(@Valid @RequestBody CreateProductRequest request) {
        return ApiResponse.success(productService.createProduct(request));
    }
    
    @GetMapping("/seller/{sellerId}/products")
    public ApiResponse<List<Product>> getSellerProducts(@PathVariable String sellerId) {
        return ApiResponse.success(productService.getSellerProducts(sellerId));
    }
    
    @PostMapping("/orders")
    public ApiResponse<Order> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.success(orderService.createOrder(request));
    }
    
    @GetMapping("/orders/{orderId}")
    public ApiResponse<Order> getOrder(@PathVariable String orderId) {
        return ApiResponse.success(orderService.getOrderById(orderId));
    }
    
    @GetMapping("/orders/no/{orderNo}")
    public ApiResponse<Order> getOrderByNo(@PathVariable String orderNo) {
        return ApiResponse.success(orderService.getOrderByOrderNo(orderNo));
    }
    
    @GetMapping("/buyer/{buyerId}/orders")
    public ApiResponse<List<Order>> getBuyerOrders(@PathVariable String buyerId) {
        return ApiResponse.success(orderService.getBuyerOrders(buyerId));
    }
    
    @GetMapping("/seller/{sellerId}/orders")
    public ApiResponse<List<Order>> getSellerOrders(@PathVariable String sellerId) {
        return ApiResponse.success(orderService.getSellerOrders(sellerId));
    }
    
    @PostMapping("/orders/pay")
    public ApiResponse<Order> payOrder(@Valid @RequestBody PaymentRequest request) {
        return ApiResponse.success(orderService.payOrder(request));
    }
    
    @PostMapping("/orders/ship")
    public ApiResponse<Order> shipOrder(@Valid @RequestBody ShipOrderRequest request) {
        return ApiResponse.success(transactionService.shipOrder(request));
    }
    
    @PostMapping("/inspection/process")
    public ApiResponse<InspectionRecord> processInspection(@Valid @RequestBody InspectionRequest request) {
        return ApiResponse.success(transactionService.processInspection(request));
    }
    
    @PostMapping("/orders/receipt")
    public ApiResponse<Order> confirmReceipt(@Valid @RequestBody ConfirmReceiptRequest request) {
        return ApiResponse.success(receiptService.confirmReceipt(request));
    }
    
    @PostMapping("/disputes")
    public ApiResponse<Dispute> createDispute(@Valid @RequestBody CreateDisputeRequest request) {
        return ApiResponse.success(disputeService.createDispute(request));
    }
    
    @GetMapping("/disputes/{disputeId}")
    public ApiResponse<Dispute> getDispute(@PathVariable String disputeId) {
        return ApiResponse.success(disputeService.getDisputeById(disputeId));
    }
    
    @GetMapping("/disputes/order/{orderId}")
    public ApiResponse<Dispute> getDisputeByOrder(@PathVariable String orderId) {
        return ApiResponse.success(disputeService.getDisputeByOrderId(orderId));
    }
    
    @GetMapping("/disputes/pending")
    public ApiResponse<List<Dispute>> getPendingDisputes() {
        return ApiResponse.success(disputeService.getPendingDisputes());
    }
    
    @PostMapping("/disputes/arbitrate")
    public ApiResponse<Dispute> processArbitration(@Valid @RequestBody ArbitrationRequest request) {
        return ApiResponse.success(disputeService.processArbitration(request));
    }
    
    @PostMapping("/orders/cancel")
    public ApiResponse<Order> cancelOrder(@Valid @RequestBody CancelOrderRequest request) {
        return ApiResponse.success(disputeService.cancelOrder(request));
    }
    
    @GetMapping("/user/{userId}/flows")
    public ApiResponse<List<FlowRecord>> getUserFlows(@PathVariable String userId) {
        return ApiResponse.success(flowService.getUserFlows(userId));
    }
    
    @GetMapping("/platform/flows")
    public ApiResponse<List<PlatformFlowRecord>> getPlatformFlows() {
        return ApiResponse.success(flowService.getPlatformFlows());
    }
}