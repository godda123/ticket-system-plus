
package com.example.ticketsystemplus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ticketsystemplus.entity.TicketOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrderMapper extends BaseMapper<TicketOrder> {
    @Update("""
    UPDATE ticket_order
    SET status = 'CANCELLED'
    WHERE order_no = #{orderNo}
      AND status = 'PENDING'
    """)
    int cancelOrder(@Param("orderNo") String orderNo);
}
