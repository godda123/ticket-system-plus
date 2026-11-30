
package com.example.ticketsystemplus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ticketsystemplus.entity.TicketInventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface InventoryMapper extends BaseMapper<TicketInventory> {
    @Update("""
    UPDATE ticket_inventory
    SET available_stock = available_stock - #{quantity}
    WHERE id = #{inventoryId}
      AND available_stock >= #{quantity}
    """)
    int decreaseStock(
            @Param("inventoryId") Long inventoryId,
            @Param("quantity") Integer quantity
    );
    @Update("""
    UPDATE ticket_inventory
    SET available_stock = available_stock + #{quantity}
    WHERE id = #{inventoryId}
    """)
    int increaseStock(
            @Param("inventoryId") Long inventoryId,
            @Param("quantity") Integer quantity
    );
}
