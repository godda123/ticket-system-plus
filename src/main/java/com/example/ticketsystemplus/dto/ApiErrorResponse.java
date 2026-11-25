package com.example.ticketsystemplus.dto;

public class ApiErrorResponse {

    private Integer status;
    private String message;

    public ApiErrorResponse(Integer status, String message) {
        this.status = status;
        this.message = message;
    }

    public Integer getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}