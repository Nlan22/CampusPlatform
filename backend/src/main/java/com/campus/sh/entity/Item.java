package com.campus.sh.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("item")
public class Item {
    @TableId(type = IdType.AUTO, value = "id")
    private Long id;
    @TableField(value = "seller_id")
    private Long userId;
    private String title;
    private String description;
    private BigDecimal price;
    @TableField(exist = false)
    private BigDecimal originalPrice;
    @TableField(value = "category_id")
    private Long categoryId;
    private String status;
    @TableField(value = "views")
    private Integer viewCount;
    @TableField(exist = false)
    private Integer likeCount;
    private String conditionLevel;
    @TableField(value = "is_sold")
    private Integer isSold;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private List<ItemImage> images;

    @TableField(exist = false)
    private User seller;
    
    @TableField(exist = false)
    private Category category;
    
    @TableField(exist = false)
    private Long subCategoryId;
}
