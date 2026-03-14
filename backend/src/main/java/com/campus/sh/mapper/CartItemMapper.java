package com.campus.sh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.sh.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {
    
    /**
     * 根据用户ID查询购物车商品列表
     * @param userId 用户ID
     * @return 购物车商品列表
     */
    List<CartItem> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID和商品ID查询购物车商品
     * @param userId 用户ID
     * @param itemId 商品ID
     * @return 购物车商品，如果不存在则返回null
     */
    CartItem selectByUserIdAndItemId(@Param("userId") Long userId, @Param("itemId") Long itemId);
    
    /**
     * 根据用户ID和商品ID删除购物车商品
     * @param userId 用户ID
     * @param itemId 商品ID
     * @return 删除条数
     */
    int deleteByUserIdAndItemId(@Param("userId") Long userId, @Param("itemId") Long itemId);
}