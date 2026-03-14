package com.campus.sh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.sh.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderItemMapper extends BaseMapper<OrderItem> {
    
    /**
     * 根据订单ID查询订单商品列表
     * @param orderId 订单ID
     * @return 订单商品列表
     */
    List<OrderItem> selectByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 根据商品ID查询订单商品列表
     * @param itemId 商品ID
     * @return 订单商品列表
     */
    List<OrderItem> selectByItemId(@Param("itemId") Long itemId);
}
