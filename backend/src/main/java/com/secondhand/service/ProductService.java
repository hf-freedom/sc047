package com.secondhand.service;

import com.secondhand.dto.CreateProductRequest;
import com.secondhand.enums.InspectionStatus;
import com.secondhand.enums.StockStatus;
import com.secondhand.model.Product;
import com.secondhand.model.User;
import com.secondhand.storage.InMemoryStorage;
import com.secondhand.util.IdGenerator;
import com.secondhand.util.TimeUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {
    
    private final InMemoryStorage storage;
    
    public ProductService(InMemoryStorage storage) {
        this.storage = storage;
    }
    
    public Product createProduct(CreateProductRequest request) {
        User seller = storage.getUsers().get(request.getSellerId());
        if (seller == null) {
            throw new RuntimeException("Seller not found");
        }
        
        Product product = Product.builder()
                .id(IdGenerator.generateUUID())
                .sellerId(request.getSellerId())
                .title(request.getTitle())
                .description(request.getDescription())
                .images(request.getImages())
                .price(request.getPrice())
                .condition(request.getCondition())
                .brand(request.getBrand())
                .model(request.getModel())
                .category(request.getCategory())
                .needInspection(request.isNeedInspection())
                .inspectionStatus(request.isNeedInspection() ? InspectionStatus.PENDING : InspectionStatus.NOT_REQUIRED)
                .stockStatus(StockStatus.IN_STOCK)
                .quantity(request.getQuantity() != null ? request.getQuantity() : 1)
                .createdAt(TimeUtils.now())
                .updatedAt(TimeUtils.now())
                .deleted(false)
                .build();
        
        storage.getProducts().put(product.getId(), product);
        return product;
    }
    
    public Product getProductById(String productId) {
        Product product = storage.getProducts().get(productId);
        if (product == null || product.isDeleted()) {
            throw new RuntimeException("Product not found");
        }
        return product;
    }
    
    public List<Product> getProductList() {
        return storage.getProducts().values().stream()
                .filter(p -> !p.isDeleted())
                .collect(Collectors.toList());
    }
    
    public List<Product> getSellerProducts(String sellerId) {
        return storage.getProducts().values().stream()
                .filter(p -> sellerId.equals(p.getSellerId()))
                .filter(p -> !p.isDeleted())
                .collect(Collectors.toList());
    }
    
    public void updateProductStock(String productId, StockStatus stockStatus) {
        Product product = getProductById(productId);
        product.setStockStatus(stockStatus);
        product.setUpdatedAt(TimeUtils.now());
    }
    
    public void updateInspectionStatus(String productId, InspectionStatus inspectionStatus) {
        Product product = getProductById(productId);
        product.setInspectionStatus(inspectionStatus);
        product.setUpdatedAt(TimeUtils.now());
    }
    
    public void deleteProduct(String productId) {
        Product product = getProductById(productId);
        if (product.getStockStatus() != StockStatus.IN_STOCK) {
            throw new RuntimeException("Cannot delete product that is not in stock");
        }
        product.setDeleted(true);
        product.setUpdatedAt(TimeUtils.now());
    }
}