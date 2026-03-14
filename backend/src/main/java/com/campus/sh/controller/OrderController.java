package com.campus.sh.controller;

import com.campus.sh.common.Result;
import com.campus.sh.entity.Order;
import com.campus.sh.service.OrderService;
import com.campus.sh.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderService orderService;

    /**
     * 创建订单
     * @param itemId 商品ID
     * @return 订单信息
     */
    @PostMapping
    @com.campus.sh.annotation.Log(operation = "创建订单", target = "订单")
    public Result createOrder(@RequestParam Long itemId) {
        Long userId = SecurityUtils.currentUserId();
        logger.info("创建订单请求：userId={}, itemId={}", userId, itemId);
        Order order = orderService.createOrder(userId, itemId);
        logger.info("创建订单成功：orderId={}, itemId={}, status={}", order.getId(), itemId, order.getStatus());
        return Result.success(order);
    }

    /**
     * 取消订单
     * @param id 订单ID
     * @return 订单信息
     */
    @PostMapping("/{id}/cancel")
    @com.campus.sh.annotation.Log(operation = "取消订单", target = "订单")
    public Result cancelOrder(@PathVariable Long id) {
        Long userId = SecurityUtils.currentUserId();
        logger.info("取消订单请求：userId={}, orderId={}", userId, id);
        Order order = orderService.cancelOrder(id, userId);
        logger.info("取消订单成功：orderId={}, status={}", id, order.getStatus());
        return Result.success(order);
    }

    /**
     * 确认收货
     * @param id 订单ID
     * @return 订单信息
     */
    @PostMapping("/{id}/confirm")
    @com.campus.sh.annotation.Log(operation = "确认收货", target = "订单")
    public Result confirmOrder(@PathVariable Long id) {
        Long userId = SecurityUtils.currentUserId();
        logger.info("确认收货请求：userId={}, orderId={}", userId, id);
        Order order = orderService.confirmOrder(id, userId);
        logger.info("确认收货成功：orderId={}, status={}", id, order.getStatus());
        return Result.success(order);
    }

    /**
     * 获取订单详情
     * @param id 订单ID
     * @return 订单信息
     */
    @GetMapping("/{id}")
    public Result getOrder(@PathVariable Long id) {
        logger.info("获取订单详情请求：orderId={}", id);
        Order order = orderService.getOrderById(id);
        if (order == null) {
            logger.warn("获取订单详情失败：订单不存在，orderId={}", id);
            return Result.error("订单不存在");
        }
        logger.info("获取订单详情成功：orderId={}, status={}", id, order.getStatus());
        return Result.success(order);
    }

    /**
     * 获取我买到的订单列表
     * @return 订单列表
     */
    @GetMapping("/bought")
    public Result getBoughtOrders() {
        Long userId = SecurityUtils.currentUserId();
        logger.info("获取我买到的订单列表请求：userId={}", userId);
        List<Order> orders = orderService.getOrdersByBuyerId(userId);
        logger.info("获取我买到的订单列表成功：userId={}, total={}", userId, orders.size());
        return Result.success(orders);
    }

    /**
     * 获取我卖出的订单列表
     * @return 订单列表
     */
    @GetMapping("/sold")
    public Result getSoldOrders() {
        Long userId = SecurityUtils.currentUserId();
        logger.info("获取我卖出的订单列表请求：userId={}", userId);
        List<Order> orders = orderService.getOrdersBySellerId(userId);
        logger.info("获取我卖出的订单列表成功：userId={}, total={}", userId, orders.size());
        return Result.success(orders);
    }
}
