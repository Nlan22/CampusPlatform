package com.campus.sh.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("review")
public class Review {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long buyerId;
    private Long sellerId;
    private Long itemId;
    private Integer rating;
    private String content;
    private LocalDateTime createdAt;
    
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private User buyer;
    
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private User seller;
    
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private Item item;
}