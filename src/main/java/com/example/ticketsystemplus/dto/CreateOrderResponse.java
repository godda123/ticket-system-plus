package com.example.ticketsystemplus.dto;

public class CreateOrderResponse {

    private String message;
    private String orderNo;

    public CreateOrderResponse(String message, String orderNo) {
        this.message = message;
        this.orderNo = orderNo;
    }

    public String getMessage() {
        return message;
    }

    public String getOrderNo() {
        return orderNo;
    }
}