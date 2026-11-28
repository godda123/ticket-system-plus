package com.example.ticketsystemplus.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderDetailResponse {

    private String orderNo;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime createdAt;

    public OrderDetailResponse(
            String orderNo,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal totalAmount,
            String status,
            LocalDateTime createdAt) {

        this.orderNo = orderNo;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}