package com.campus.sh.controller;

import com.campus.sh.common.Result;
import com.campus.sh.entity.CartItem;
import com.campus.sh.entity.Item;
import com.campus.sh.mapper.CartItemMapper;
import com.campus.sh.mapper.ItemMapper;
import com.campus.sh.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    private static final Logger log = LoggerFactory.getLogger(CartController.class);
    private final CartItemMapper cartItemMapper;
    private final ItemMapper itemMapper;

    public CartController(CartItemMapper cartItemMapper, ItemMapper itemMapper) {
        this.cartItemMapper = cartItemMapper;
        this.itemMapper = itemMapper;
    }

    @PostMapping("/items/{id}")
    @com.campus.sh.annotation.Log(operation = "添加商品到购物车", target = "购物车")
    public Result addToCart(@PathVariable Long id, @RequestParam(defaultValue = "1") Integer quantity) {
        Long userId = SecurityUtils.currentUserId();
        log.info("添加商品到购物车请求：userId={}, itemId={}, quantity={}", userId, id, quantity);
        
        // 检查商品是否存在
        Item item = itemMapper.selectById(id);
        if (item == null) {
            log.info("添加商品到购物车失败：商品不存在，itemId={}", id);
            return Result.error("商品不存在");
        }
        
        // 检查商品是否已下架或已售出
        if (!"APPROVED".equals(item.getStatus())) {
            log.info("添加商品到购物车失败：商品已下架或已售出，itemId={}, status={}", id, item.getStatus());
            return Result.error("商品已下架或已售出");
        }
        
        // 检查购物车中是否已存在该商品
        CartItem existingItem = cartItemMapper.selectByUserIdAndItemId(userId, id);
        if (existingItem != null) {
            // 更新数量
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            existingItem.setUpdatedAt(LocalDateTime.now());
            cartItemMapper.updateById(existingItem);
            log.info("更新购物车商品数量成功：userId={}, itemId={}, quantity={}", userId, id, existingItem.getQuantity());
            return Result.success("商品已添加到购物车");
        }
        
        // 添加到购物车
        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setItemId(id);
        cartItem.setQuantity(quantity);
        cartItem.setCreatedAt(LocalDateTime.now());
        cartItem.setUpdatedAt(LocalDateTime.now());
        cartItemMapper.insert(cartItem);
        
        log.info("添加商品到购物车成功：userId={}, itemId={}, quantity={}", userId, id, quantity);
        return Result.success("商品已添加到购物车");
    }

    @DeleteMapping("/items/{id}")
    @com.campus.sh.annotation.Log(operation = "从购物车删除商品", target = "购物车")
    public Result removeFromCart(@PathVariable Long id) {
        Long userId = SecurityUtils.currentUserId();
        log.info("从购物车删除商品请求：userId={}, itemId={}", userId, id);
        
        int result = cartItemMapper.deleteByUserIdAndItemId(userId, id);
        
        if (result > 0) {
            log.info("从购物车删除商品成功：userId={}, itemId={}", userId, id);
            return Result.success("商品已从购物车删除");
        } else {
            log.info("从购物车删除商品失败：商品不在购物车中，userId={}, itemId={}", userId, id);
            return Result.error("商品不在购物车中");
        }
    }

    @PutMapping("/items/{id}/quantity")
    @com.campus.sh.annotation.Log(operation = "更新购物车商品数量", target = "购物车")
    public Result updateQuantity(@PathVariable Long id, @RequestParam Integer quantity) {
        Long userId = SecurityUtils.currentUserId();
        log.info("更新购物车商品数量请求：userId={}, itemId={}, quantity={}", userId, id, quantity);
        
        if (quantity <= 0) {
            log.info("更新购物车商品数量失败：数量必须大于0，userId={}, itemId={}, quantity={}", userId, id, quantity);
            return Result.error("数量必须大于0");
        }
        
        CartItem cartItem = cartItemMapper.selectByUserIdAndItemId(userId, id);
        if (cartItem == null) {
            log.info("更新购物车商品数量失败：商品不在购物车中，userId={}, itemId={}", userId, id);
            return Result.error("商品不在购物车中");
        }
        
        cartItem.setQuantity(quantity);
        cartItem.setUpdatedAt(LocalDateTime.now());
        cartItemMapper.updateById(cartItem);
        
        log.info("更新购物车商品数量成功：userId={}, itemId={}, quantity={}", userId, id, quantity);
        return Result.success("购物车商品数量已更新");
    }

    @GetMapping
    public Result getCartItems() {
        Long userId = SecurityUtils.currentUserId();
        log.info("获取购物车商品列表请求：userId={}", userId);
        
        List<CartItem> cartItems = cartItemMapper.selectByUserId(userId);
        
        // 加载商品详情
        for (CartItem cartItem : cartItems) {
            Item item = itemMapper.selectById(cartItem.getItemId());
            if (item != null) {
                cartItem.setItem(item);
            }
        }
        
        log.info("获取购物车商品列表成功：userId={}, total={}", userId, cartItems.size());
        return Result.success(cartItems);
    }

    @DeleteMapping
    @com.campus.sh.annotation.Log(operation = "清空购物车", target = "购物车")
    public Result clearCart() {
        Long userId = SecurityUtils.currentUserId();
        log.info("清空购物车请求：userId={}", userId);
        
        int result = cartItemMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getUserId, userId)
        );
        
        log.info("清空购物车成功：userId={}, deleted={}", userId, result);
        return Result.success("购物车已清空");
    }
}
