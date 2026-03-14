package com.campus.sh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.sh.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderMapper extends BaseMapper<Order> {
    
    /**
     * 根据买家ID查询订单列表
     * @param buyerId 买家ID
     * @return 订单列表
     */
    List<Order> selectByBuyerId(@Param("buyerId") Long buyerId);
    
    /**
     * 根据卖家ID查询订单列表
     * @param sellerId 卖家ID
     * @return 订单列表
     */
    List<Order> selectBySellerId(@Param("sellerId") Long sellerId);
    
    /**
     * 根据订单号查询订单
     * @param orderNo 订单号
     * @return 订单信息
     */
    Order selectByOrderNo(@Param("orderNo") String orderNo);
    
    /**
     * 查询订单详情，包含订单商品
     * @param id 订单ID
     * @return 订单信息
     */
    Order selectDetailById(@Param("id") Long id);
}
