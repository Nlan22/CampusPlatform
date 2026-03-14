package com.campus.sh.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.sh.dto.ItemCreateRequest;
import com.campus.sh.dto.ItemUpdateRequest;
import com.campus.sh.entity.Item;
import com.campus.sh.entity.ItemImage;
import com.campus.sh.entity.User;
import com.campus.sh.enums.ItemStatus;
import com.campus.sh.mapper.ItemImageMapper;
import com.campus.sh.mapper.ItemMapper;
import com.campus.sh.mapper.UserMapper;
import com.campus.sh.util.SecurityUtils;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
public class ItemService {

    private static final Logger logger = LoggerFactory.getLogger(ItemService.class);
    
    private final ItemMapper itemMapper;
    private final ItemImageMapper itemImageMapper;
    private final UserMapper userMapper;

    public ItemService(ItemMapper itemMapper,
                       ItemImageMapper itemImageMapper,
                       UserMapper userMapper) {
        this.itemMapper = itemMapper;
        this.itemImageMapper = itemImageMapper;
        this.userMapper = userMapper;
    }

    @Transactional
    public Item createItem(Long sellerId, ItemCreateRequest req) {
        logger.info("用户 [{}] 创建商品，标题: {}", sellerId, req.getTitle());
        Item item = new Item();
        item.setUserId(sellerId);
        item.setCategoryId(req.getCategoryId());
        item.setTitle(req.getTitle());
        item.setDescription(req.getDescription());
        item.setPrice(req.getPrice());
        item.setStatus(ItemStatus.PENDING.name());
        item.setCreatedAt(null);
        item.setUpdatedAt(null);
        itemMapper.insert(item);

        saveImages(item.getId(), req.getImageUrls());
        logger.info("商品创建成功，ID: {}", item.getId());
        return item;
    }

    @Transactional
    public Item updateItem(Long sellerId, ItemUpdateRequest req) {
        logger.info("用户 [{}] 更新商品，ID: {}", sellerId, req.getId());
        Item item = itemMapper.selectById(req.getId());
        if (item == null) {
            logger.warn("商品不存在，ID: {}", req.getId());
            throw new IllegalArgumentException("商品不存在");
        }
        if (!item.getUserId().equals(sellerId)) {
            logger.warn("用户 [{}] 试图修改他人商品，商品ID: {}", sellerId, req.getId());
            throw new IllegalArgumentException("只能修改自己的商品");
        }
        if (ItemStatus.OFFLINE.name().equals(item.getStatus()) || ItemStatus.SOLD.name().equals(item.getStatus())) {
            logger.warn("用户 [{}] 试图修改已下架或已售出商品，商品ID: {}", sellerId, req.getId());
            throw new IllegalArgumentException("状态不允许修改");
        }
        item.setCategoryId(req.getCategoryId());
        item.setTitle(req.getTitle());
        item.setDescription(req.getDescription());
        item.setPrice(req.getPrice());
        item.setStatus(ItemStatus.PENDING.name());
        item.setUpdatedAt(null);
        itemMapper.updateById(item);

        // replace images
        itemImageMapper.delete(new LambdaQueryWrapper<ItemImage>().eq(ItemImage::getItemId, item.getId()));
        saveImages(item.getId(), req.getImageUrls());
        logger.info("商品更新成功，ID: {}", item.getId());
        return item;
    }

    public Page<Item> pageItems(String keyword, Long campusId, Long categoryId, ItemStatus status, String sortBy, int page, int size, Long sellerId) {
        logger.debug("分页查询商品，关键词: {}, 分类: {}, 状态: {}, 排序: {}, 页码: {}, 每页条数: {}, 卖家ID: {}", 
                keyword, categoryId, status, sortBy, page, size, sellerId);
        
        try {
            // 使用LambdaQueryWrapper构建查询条件
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Item> wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            
            // 添加查询条件
            if (keyword != null && !keyword.isBlank()) {
                wrapper.like(Item::getTitle, keyword);
            }
            if (categoryId != null) {
                wrapper.eq(Item::getCategoryId, categoryId);
            }
            if (status != null) {
                wrapper.eq(Item::getStatus, status.name());
            }
            if (sellerId != null) {
                wrapper.eq(Item::getUserId, sellerId);
            }
            
            // 添加排序
            if ("price_asc".equals(sortBy)) {
                wrapper.orderByAsc(Item::getPrice);
            } else if ("price_desc".equals(sortBy)) {
                wrapper.orderByDesc(Item::getPrice);
            } else if ("views".equals(sortBy)) {
                wrapper.orderByDesc(Item::getViewCount);
            } else {
                // 默认按创建时间降序
                wrapper.orderByDesc(Item::getCreatedAt);
            }
            
            // 执行分页查询
            Page<Item> result = itemMapper.selectPage(new Page<>(page, size), wrapper);
            
            // 填充关联的图片、卖家信息，保证前端能直接展示
            fillItemRelations(result.getRecords());
            logger.debug("商品查询结果，总条数: {}, 总页数: {}", result.getTotal(), result.getPages());
            return result;
        } catch (Exception e) {
            logger.error("商品查询失败: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * 使用PageHelper分页查询商品列表
     * @param keyword 搜索关键词
     * @param categoryId 分类ID
     * @param sortBy 排序方式
     * @param page 页码
     * @param size 每页条数
     * @return 商品列表
     */
    public List<Item> pageItemsWithPageHelper(String keyword, Long campusId, Long categoryId, String sortBy, int page, int size) {
        logger.debug("使用PageHelper分页查询商品，关键词: {}, 分类: {}, 排序: {}, 页码: {}, 每页条数: {}", 
                keyword, categoryId, sortBy, page, size);
        
        // 启用PageHelper分页
        com.github.pagehelper.PageHelper.startPage(page, size);
        
        // 执行查询
        LambdaQueryWrapper<Item> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Item::getTitle, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(Item::getCategoryId, categoryId);
        }
        // 使用APPROVED状态的字符串值进行查询
        wrapper.eq(Item::getStatus, ItemStatus.APPROVED.name()); // APPROVED表示已通过审核
        
        // 排序逻辑
        if ("price_asc".equals(sortBy)) {
            wrapper.orderByAsc(Item::getPrice);
        } else if ("price_desc".equals(sortBy)) {
            wrapper.orderByDesc(Item::getPrice);
        } else if ("views".equals(sortBy)) {
            wrapper.orderByDesc(Item::getViewCount);
        } else {
            // 默认按创建时间降序
            wrapper.orderByDesc(Item::getCreatedAt);
        }
        
        List<Item> items = itemMapper.selectList(wrapper);
        // 同样填充关联数据
        fillItemRelations(items);
        logger.debug("PageHelper查询结果: {} 条", items.size());
        
        return items;
    }

    public Item getDetail(Long id) {
        logger.info("查询商品详情，ID: {}", id);
        Item item = itemMapper.selectById(id);
        if (item != null) {
            // 增加浏览量
            itemMapper.incrementViews(id);
            // 填充图片、卖家信息
            fillSingleItemRelations(item);
            logger.debug("商品详情查询成功，ID: {}, 标题: {}", id, item.getTitle());
        } else {
            logger.warn("商品不存在，ID: {}", id);
        }
        return item;
    }

    public void changeStatus(Long itemId, ItemStatus status, String rejectReason) {
        logger.info("修改商品状态，ID: {}, 状态: {}, 拒绝原因: {}", itemId, status, rejectReason);
        Item item = itemMapper.selectById(itemId);
        if (item == null) {
            logger.warn("商品不存在，ID: {}", itemId);
            throw new IllegalArgumentException("商品不存在");
        }
        // 使用ItemStatus枚举的名称作为字符串状态值
        item.setStatus(status.name());
        // updatedAt由数据库自动更新，不需要手动设置
        item.setUpdatedAt(null);
        itemMapper.updateById(item);
        logger.info("商品状态修改成功，ID: {}, 新状态: {}", itemId, status);
    }

    private void saveImages(Long itemId, List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            logger.debug("商品 [{}] 无图片", itemId);
            return;
        }
        for (String url : urls) {
            ItemImage img = new ItemImage();
            img.setItemId(itemId);
            img.setUrl(url);
            // createdAt由数据库自动生成，不需要手动设置
            img.setCreatedAt(null);
            itemImageMapper.insert(img);
        }
        logger.debug("商品 [{}] 保存了 {} 张图片", itemId, urls.size());
    }

    /**
     * 为商品列表填充图片、卖家信息，便于前端直接展示
     */
    public void fillItemRelations(List<Item> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        for (Item item : items) {
            try {
                fillSingleItemRelations(item);
            } catch (Exception e) {
                logger.error("填充商品关联信息失败，商品ID: {}", item.getId(), e);
                // 继续处理下一个商品，不影响整个列表
            }
        }
    }

    /**
     * 为单个商品填充图片、卖家信息
     */
    private void fillSingleItemRelations(Item item) {
        if (item == null) {
            return;
        }
        try {
            // 图片
            List<ItemImage> images = itemImageMapper.selectList(
                    new LambdaQueryWrapper<ItemImage>().eq(ItemImage::getItemId, item.getId()));
            item.setImages(images);

            // 卖家信息
            if (item.getUserId() != null) {
                User seller = userMapper.selectById(item.getUserId());
                item.setSeller(seller);
            }
        } catch (Exception e) {
            logger.error("填充单个商品关联信息失败，商品ID: {}", item.getId(), e);
            // 继续执行，不抛出异常
        }
    }
}