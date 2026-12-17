
package com.example.ticketsystemplus.service;
import com.example.ticketsystemplus.dto.CreateOrderRequest;
import com.example.ticketsystemplus.entity.TicketOrder;
import com.example.ticketsystemplus.mapper.InventoryMapper;
import com.example.ticketsystemplus.mapper.OrderMapper;
import org.springframework.stereotype.Service;
import com.example.ticketsystemplus.entity.TicketInventory;
import com.example.ticketsystemplus.mapper.UserMapper;
import com.example.ticketsystemplus.entity.User;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import com.example.ticketsystemplus.exception.BusinessException;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.ticketsystemplus.dto.OrderDetailResponse;
import java.util.List;
import com.example.ticketsystemplus.dto.OrderDetailResponse;
import java.util.ArrayList;

@Service
public class OrderService {

    private final OrderMapper orderMapper;
    private final InventoryMapper inventoryMapper;
    private final UserMapper userMapper;

    public OrderService(
            OrderMapper orderMapper,
            InventoryMapper inventoryMapper,
            UserMapper userMapper) {
        this.orderMapper = orderMapper;
        this.inventoryMapper = inventoryMapper;
        this.userMapper = userMapper;
    }

    public TicketInventory getInventoryById(Long inventoryId) {
        return inventoryMapper.selectById(inventoryId);
    }

    public void validateOrderRequest(CreateOrderRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("下单请求不能为空");
        }

        if (request.getInventoryId() == null) {
            throw new IllegalArgumentException("票档ID不能为空");
        }

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new IllegalArgumentException("购买数量必须大于0");
        }
    }


    public User validateUser(Long userId) {
        User user = userMapper.selectById(userId);

        if (user == null) {
            throw new BusinessException(
                    HttpStatus.NOT_FOUND,
                    "用户不存在"
            );
        }

        return user;
    }

    @Transactional
    public String createOrder(Long userId, CreateOrderRequest request) {
        validateOrderRequest(request);

        User user = validateUser(userId);

        TicketInventory inventory = validateInventory(request.getInventoryId());

        int rows = inventoryMapper.decreaseStock(
                request.getInventoryId(),
                request.getQuantity()
        );

        if (rows == 0) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "库存不足或票档不存在"
            );
        }

        BigDecimal totalAmount = inventory.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        TicketOrder order = new TicketOrder();

        order.setUserId(user.getId());
        order.setInventoryId(inventory.getId());
        order.setQuantity(request.getQuantity());
        order.setUnitPrice(inventory.getPrice());
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING");

        String orderNo = UUID.randomUUID().toString().replace("-", "");
        order.setOrderNo(orderNo);

        int result = orderMapper.insert(order);

        if (result != 1) {
            throw new RuntimeException("订单创建失败");
        }

        return orderNo;

    }

    public TicketInventory validateInventory(Long inventoryId) {
        TicketInventory inventory = getInventoryById(inventoryId);

        if (inventory == null) {
            throw new BusinessException(
                    HttpStatus.NOT_FOUND,
                    "票档不存在"
            );
        }

        return inventory;
    }

    public OrderDetailResponse getOrderByOrderNo(String orderNo, Long userId) {

        QueryWrapper<TicketOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("order_no", orderNo);

        TicketOrder order = orderMapper.selectOne(wrapper);

        if (order == null) {
            throw new BusinessException(
                    HttpStatus.NOT_FOUND,
                    "订单不存在"
            );
        }

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(
                    HttpStatus.FORBIDDEN,
                    "无权查看该订单"
            );
        }

        return new OrderDetailResponse(
                order.getOrderNo(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }

    public List<OrderDetailResponse> getOrdersByUserId(Long userId) {

        validateUser(userId);

        QueryWrapper<TicketOrder> wrapper = new QueryWrapper<>();

        wrapper.eq("user_id", userId);

        List<TicketOrder> orders = orderMapper.selectList(wrapper);

        List<OrderDetailResponse> responses = new ArrayList<>();

        for (TicketOrder order : orders) {
            OrderDetailResponse response = new OrderDetailResponse(
                    order.getOrderNo(),
                    order.getQuantity(),
                    order.getUnitPrice(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    order.getCreatedAt()
            );
            responses.add(response);
        }
        return responses;
    }
    @Transactional
    public String cancelOrder(String orderNo) {
        return cancelOrder(orderNo, null);
    }

    @Transactional
    public String cancelOrder(String orderNo, Long userId) {

        QueryWrapper<TicketOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("order_no", orderNo);

        TicketOrder order = orderMapper.selectOne(wrapper);

        if (order == null) {
            throw new BusinessException(
                    HttpStatus.NOT_FOUND,
                    "订单不存在"
            );
        }

        if (userId != null && !order.getUserId().equals(userId)) {
            throw new BusinessException(
                    HttpStatus.FORBIDDEN,
                    "无权取消该订单"
            );
        }

        int updatedRows = orderMapper.cancelOrder(orderNo);

        if (updatedRows == 0) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "订单状态不允许取消"
            );
        }

        int restoredRows = inventoryMapper.increaseStock(
                order.getInventoryId(),
                order.getQuantity()
        );

        if (restoredRows == 0) {
            throw new BusinessException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "库存恢复失败"
            );
        }

        return "订单取消成功";
    }

    @Transactional
    public String payOrder(String orderNo, Long userId) {

        // 1. 根据订单号查询订单
        QueryWrapper<TicketOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("order_no", orderNo);

        TicketOrder order = orderMapper.selectOne(wrapper);

        if (order == null) {
            throw new BusinessException(
                    HttpStatus.NOT_FOUND,
                    "订单不存在"
            );
        }

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(
                    HttpStatus.FORBIDDEN,
                    "无权支付该订单"
            );
        }

        // 2. 尝试将订单状态修改为 PAID
        int updatedRows = orderMapper.payOrder(orderNo);

        if (updatedRows == 0) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "订单状态不允许支付"
            );
        }
        return "订单支付成功";
    }

}
