package com.example.ticketsystemplus.controller;

import com.example.ticketsystemplus.dto.CreateOrderRequest;
import com.example.ticketsystemplus.service.OrderService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public String createOrder(@RequestBody CreateOrderRequest request) {
        orderService.createOrder(request);
        return "订单创建成功";
    }

    @PostMapping("/test-rollback")
    public String testRollback() {
        orderService.testTransactionRollback(1L, 2);
        return "测试完成";
    }

}
