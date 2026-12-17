package com.example.ticketsystemplus.task;

import com.example.ticketsystemplus.mapper.OrderMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.example.ticketsystemplus.entity.TicketOrder;
import java.util.List;
import com.example.ticketsystemplus.service.OrderService;
import com.example.ticketsystemplus.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class OrderTimeoutTask {

    private static final Logger log = LoggerFactory.getLogger(OrderTimeoutTask.class);
    private final OrderMapper orderMapper;
    private final OrderService orderService;

    public OrderTimeoutTask(
            OrderMapper orderMapper,
            OrderService orderService
    ) {
        this.orderMapper = orderMapper;
        this.orderService = orderService;
    }

    @Scheduled(fixedDelay = 60000)
    public void cancelExpiredOrders() {
        log.info("开始检查超时订单");

        // 查询所有超时订单
        List<TicketOrder> expiredOrders =
                orderMapper.selectExpiredOrders(100);

        // 遍历超时订单
        for (TicketOrder order : expiredOrders) {

            try {
                log.info("发现超时订单：{}", order.getOrderNo());

                // 调用取消订单业务
                orderService.cancelOrder(order.getOrderNo());

                log.info("订单自动取消成功：{}", order.getOrderNo());

            } catch (BusinessException e) {

                log.warn("订单自动取消失败：{}，原因：{}", order.getOrderNo(), e.getMessage());
            }
        }
    }
}