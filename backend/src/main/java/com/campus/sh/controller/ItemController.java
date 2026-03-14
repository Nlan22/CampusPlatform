package com.campus.sh.controller;

import com.campus.sh.annotation.Log;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.sh.common.Result;
import com.campus.sh.dto.ItemCreateRequest;
import com.campus.sh.dto.ItemUpdateRequest;
import com.campus.sh.entity.Item;
import com.campus.sh.enums.ItemStatus;
import com.campus.sh.service.ItemService;
import com.campus.sh.util.SecurityUtils;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器，处理商品的创建、更新、查询、下架和标记售出等请求
 */
@RestController
@RequestMapping("/items")
public class ItemController {

    private static final Logger log = LoggerFactory.getLogger(ItemController.class);
    
    private final ItemService itemService;

    /**
     * 构造函数，注入商品服务
     * @param itemService 商品服务
     */
    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * 创建商品接口
     * @param req 商品创建请求，包含商品的基本信息和图片URL
     * @return 创建成功返回商品信息，失败返回错误信息
     */
    @PostMapping
    @Log(operation = "创建商品", target = "商品")
    public Result create(@Valid @RequestBody ItemCreateRequest req) {
        Long uid = SecurityUtils.currentUserId();
        if (uid == null) {
            log.info("创建商品失败：用户未登录");
            return Result.error("用户未登录");
        }
        log.info("创建商品请求：userId={}, title={}, price={}, categoryId={}", 
                 uid, req.getTitle(), req.getPrice(), req.getCategoryId());
        try {
            Item item = itemService.createItem(uid, req);
            log.info("创建商品成功：itemId={}, title={}", item.getId(), item.getTitle());
            return Result.success(item);
        } catch (Exception e) {
            log.error("创建商品失败：{}", e.getMessage(), e);
            return Result.error("创建商品失败：" + e.getMessage());
        }
    }

    /**
     * 更新商品接口
     * @param id 商品ID
     * @param req 商品更新请求，包含更新后的商品信息
     * @return 更新成功返回商品信息，失败返回错误信息
     */
    @PutMapping("/{id}")
    @Log(operation = "更新商品", target = "商品")
    public Result update(@PathVariable Long id, @Valid @RequestBody ItemUpdateRequest req) {
        Long uid = SecurityUtils.currentUserId();
        log.info("更新商品请求：userId={}, itemId={}, title={}", uid, id, req.getTitle());
        req.setId(id);
        Item item = itemService.updateItem(uid, req);
        log.info("更新商品成功：itemId={}, title={}", item.getId(), item.getTitle());
        return Result.success(item);
    }

    /**
     * 分页查询商品接口
     * @param page 当前页码，默认为1
     * @param size 每页条数，默认为10
     * @param keyword 搜索关键词，可选
     * @param categoryId 分类ID，可选
     * @param sortBy 排序方式，可选：createdAt, price_asc, price_desc, views
     * @param sellerId 卖家ID，可选，用于查询特定用户的商品
     * @return 商品分页列表
     */
    @GetMapping
    public Result page(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String categoryId,
                       @RequestParam(required = false) String sortBy,
                       @RequestParam(required = false) Long sellerId) {
        // 将字符串类型的ID参数安全地转换为Long，避免空字符串导致400错误
        Long categoryIdLong = null;
        try {
            if (categoryId != null && !categoryId.isBlank()) {
                categoryIdLong = Long.parseLong(categoryId);
            }
        } catch (NumberFormatException e) {
            log.warn("分页查询商品时ID参数格式错误：categoryId={}", categoryId);
        }

        log.info("分页查询商品请求：page={}, size={}, keyword={}, categoryId={}, sortBy={}, sellerId={}",
                 page, size, keyword, categoryIdLong, sortBy, sellerId);
        try {
            // 调用服务层方法，传入sellerId参数，只返回已审核的商品
            Page<Item> res = itemService.pageItems(keyword, null, categoryIdLong, ItemStatus.APPROVED, sortBy, page, size, sellerId);
            log.info("分页查询商品成功：total={}, current={}, size={}", 
                     res.getTotal(), res.getCurrent(), res.getSize());
            return Result.success(res);
        } catch (Exception e) {
            log.error("分页查询商品失败：{}", e.getMessage(), e);
            return Result.error("查询商品失败：" + e.getMessage());
        }
    }

    /**
     * 获取商品详情接口
     * @param id 商品ID
     * @return 商品详情，包含商品的基本信息和图片列表
     */
    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id) {
        log.info("获取商品详情请求：itemId={}", id);
        Item item = itemService.getDetail(id);
        if (item == null) {
            log.info("获取商品详情失败：itemId={}，未找到商品", id);
            return Result.error("未找到商品");
        }
        log.info("获取商品详情成功：itemId={}, title={}", item.getId(), item.getTitle());
        return Result.success(item);
    }

    /**
     * 下架商品接口
     * @param id 商品ID
     * @return 下架成功返回成功信息，失败返回错误信息
     */
    @PostMapping("/{id}/offline")
    @Log(operation = "下架商品", target = "商品")
    public Result offline(@PathVariable Long id) {
        Long uid = SecurityUtils.currentUserId();
        log.info("下架商品请求：userId={}, itemId={}", uid, id);
        Item item = itemService.getDetail(id);
        if (item == null) {
            log.info("下架商品失败：itemId={}，不存在", id);
            return Result.error("不存在");
        }
        if (!item.getUserId().equals(uid)) {
            log.info("下架商品失败：userId={}，只能下架自己的商品", uid);
            return Result.error("只能下架自己的商品");
        }
        itemService.changeStatus(id, ItemStatus.OFFLINE, null);
        log.info("下架商品成功：itemId={}", id);
        return Result.success("已下架");
    }

    /**
     * 标记商品为售出接口
     * @param id 商品ID
     * @return 标记成功返回成功信息，失败返回错误信息
     */
    @PostMapping("/{id}/sold")
    @Log(operation = "标记商品售出", target = "商品")
    public Result sold(@PathVariable Long id) {
        Long uid = SecurityUtils.currentUserId();
        log.info("标记商品售出请求：userId={}, itemId={}", uid, id);
        Item item = itemService.getDetail(id);
        if (item == null) {
            log.info("标记商品售出失败：itemId={}，不存在", id);
            return Result.error("不存在");
        }
        if (!item.getUserId().equals(uid)) {
            log.info("标记商品售出失败：userId={}，只能修改自己的商品", uid);
            return Result.error("只能修改自己的商品");
        }
        itemService.changeStatus(id, ItemStatus.SOLD, null);
        log.info("标记商品售出成功：itemId={}", id);
        return Result.success("已标记售出");
    }
    
    /**
     * 使用PageHelper分页查询商品接口
     * @param page 当前页码，默认为1
     * @param size 每页条数，默认为10
     * @param keyword 搜索关键词，可选
     * @param categoryId 分类ID，可选
     * @param sortBy 排序方式，可选：createdAt, price_asc, price_desc, views
     * @return 商品分页列表
     */
    @GetMapping("/pagehelper")
    public Result pageWithPageHelper(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) Long categoryId,
                                     @RequestParam(required = false) String sortBy) {
        log.info("PageHelper分页查询商品请求：page={}, size={}, keyword={}, categoryId={}, sortBy={}", 
                 page, size, keyword, categoryId, sortBy);
        List<Item> items = itemService.pageItemsWithPageHelper(keyword, null, categoryId, sortBy, page, size);
        // PageHelper会自动将分页信息放入ThreadLocal，可以通过PageInfo获取
        com.github.pagehelper.PageInfo<Item> pageInfo = new com.github.pagehelper.PageInfo<>(items);
        log.info("PageHelper分页查询商品成功：total={}, pages={}, current={}", 
                 pageInfo.getTotal(), pageInfo.getPages(), pageInfo.getPageNum());
        return Result.success(pageInfo);
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public Result health() {
        log.info("健康检查请求");
        return Result.success("OK");
    }
}
