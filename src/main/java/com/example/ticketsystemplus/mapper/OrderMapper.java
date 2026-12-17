
package com.example.ticketsystemplus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ticketsystemplus.entity.TicketOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<TicketOrder> {
    @Update("""
    UPDATE ticket_order
    SET status = 'CANCELLED'
    WHERE order_no = #{orderNo}
      AND status = 'PENDING'
    """)
    int cancelOrder(@Param("orderNo") String orderNo);

    @Update("""
    UPDATE ticket_order
    SET status = 'PAID'
    WHERE order_no = #{orderNo}
      AND status = 'PENDING'
    """)
    int payOrder(@Param("orderNo") String orderNo);

    @Select("""
    SELECT *
    FROM ticket_order
    WHERE status = 'PENDING'
      AND created_at <= DATE_SUB(NOW(), INTERVAL 15 MINUTE)
    ORDER BY created_at ASC
    LIMIT #{limit}
    """)
    List<TicketOrder> selectExpiredOrders(@Param("limit") int limit);
}
