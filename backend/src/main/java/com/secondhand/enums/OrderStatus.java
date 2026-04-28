package com.secondhand.enums;

public enum OrderStatus {
    PENDING_PAYMENT,      
    PENDING_SHIPMENT,     
    PENDING_INSPECTION,   
    INSPECTION_FAILED,    
    PENDING_RECEIPT,      
    COMPLETED,            
    CANCELLED,            
    IN_DISPUTE,           
    REFUNDED              
}