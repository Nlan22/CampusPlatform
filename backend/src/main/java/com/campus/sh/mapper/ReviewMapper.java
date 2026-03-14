package com.campus.sh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.sh.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
    
    /**
     * 根据商品ID查询评价列表
     * @param itemId 商品ID
     * @return 评价列表
     */
    List<Review> selectByItemId(@Param("itemId") Long itemId);
    
    /**
     * 根据订单ID查询评价
     * @param orderId 订单ID
     * @return 评价，如果不存在则返回null
     */
    Review selectByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 根据用户ID查询收到的评价列表
     * @param userId 用户ID
     * @return 评价列表
     */
    List<Review> selectReceivedByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID查询发出的评价列表
     * @param userId 用户ID
     * @return 评价列表
     */
    List<Review> selectGivenByUserId(@Param("userId") Long userId);
}