package com.campus.sh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.sh.entity.Item;
import com.campus.sh.enums.ItemStatus;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ItemMapper extends BaseMapper<Item> {
    
    /**
     * 查询用户发布的商品列表
     * @param sellerId 卖家ID
     * @return 商品列表
     */
    List<Item> selectBySellerId(@Param("sellerId") Long sellerId);
    
    /**
     * 按照状态查询商品
     * @param status 商品状态
     * @return 商品列表
     */
    List<Item> selectByStatus(@Param("status") ItemStatus status);
    
    /**
     * 增加商品浏览量
     * @param itemId 商品ID
     * @return 更新条数
     */
    int incrementViews(@Param("itemId") Long itemId);
}
