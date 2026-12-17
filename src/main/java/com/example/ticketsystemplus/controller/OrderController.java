package com.example.ticketsystemplus.controller;

import com.example.ticketsystemplus.dto.CreateOrderRequest;
import com.example.ticketsystemplus.dto.OrderDetailResponse;
import com.example.ticketsystemplus.service.OrderService;
import com.example.ticketsystemplus.util.UserContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.ticketsystemplus.dto.CreateOrderResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateOrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Long currentUserId = UserContext.getUserId();
        String orderNo = orderService.createOrder(currentUserId, request);

        return new CreateOrderResponse(
                "订单创建成功",
                orderNo
        );
    }

    @GetMapping("/my")
    public List<OrderDetailResponse> getMyOrders() {
        Long currentUserId = UserContext.getUserId();
        return orderService.getOrdersByUserId(currentUserId);
    }

    @GetMapping("/{orderNo}")
    public OrderDetailResponse getOrderByOrderNo(
            @PathVariable String orderNo) {
        return orderService.getOrderByOrderNo(orderNo, UserContext.getUserId());
    }

    @PostMapping("/{orderNo}/cancel")
    public String cancelOrder(@PathVariable String orderNo) {
        return orderService.cancelOrder(orderNo, UserContext.getUserId());
    }

    @PostMapping("/{orderNo}/pay")
    public String payOrder(@PathVariable String orderNo) {
        return orderService.payOrder(orderNo, UserContext.getUserId());
    }
}
