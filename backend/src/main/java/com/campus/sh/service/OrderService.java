package com.campus.sh.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.sh.entity.*;
import com.campus.sh.enums.ItemStatus;
import com.campus.sh.mapper.*;
import com.campus.sh.util.OrderNoUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private ItemImageMapper itemImageMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    @Transactional
    public Order createOrder(Long buyerId, Long itemId) {
        logger.info("用户 [{}] 创建订单，商品ID: {}", buyerId, itemId);

        // 1. 验证商品是否存在且未售出
        Item item = itemMapper.selectById(itemId);
        if (item == null) {
            logger.warn("商品不存在，ID: {}", itemId);
            throw new IllegalArgumentException("商品不存在");
        }
        // 移除isSold检查，因为Item实体类中没有isSold字段
        if (!"APPROVED".equals(item.getStatus())) {
            logger.warn("商品未审核通过，ID: {}", itemId);
            throw new IllegalArgumentException("商品未审核通过");
        }

        // 2. 生成订单号
        String orderNo = OrderNoUtil.generateOrderNo();

        // 3. 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
         order.setBuyerId(buyerId);
        order.setSellerId(item.getUserId()); // 将getSellerId()改为getUserId()
        order.setTotalAmount(item.getPrice());
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        // 4. 创建订单商品
        OrderItem orderItem = new OrderItem();
        orderItem.setOrderId(order.getId());
        orderItem.setItemId(itemId);
        orderItem.setQuantity(1);
        orderItem.setPrice(item.getPrice());
        orderItem.setCreatedAt(LocalDateTime.now());
        orderItemMapper.insert(orderItem);

        // 5. 更新商品状态为已售出
        item.setStatus(ItemStatus.SOLD.name());
        item.setUpdatedAt(LocalDateTime.now());
        itemMapper.updateById(item);

        // 6. 创建聊天会话
        createChatSession(buyerId, item.getUserId(), itemId); // 将getSellerId()改为getUserId()

        logger.info("订单创建成功，订单号: {}", orderNo);
        return order;
    }

    @Transactional
    public Order cancelOrder(Long orderId, Long userId) {
        logger.info("用户 [{}] 取消订单，订单ID: {}", userId, orderId);

        // 1. 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            logger.warn("订单不存在，ID: {}", orderId);
            throw new IllegalArgumentException("订单不存在");
        }

        // 2. 验证用户身份
        if (!order.getBuyerId().equals(userId)) {
            logger.warn("用户 [{}] 无权取消订单 [{}]", userId, orderId);
            throw new IllegalArgumentException("无权取消该订单");
        }

        // 3. 验证订单状态
        if (!order.getStatus().equals("PENDING")) {
            logger.warn("订单 [{}] 状态为 [{}]，无法取消", orderId, order.getStatus());
            throw new IllegalArgumentException("该订单状态无法取消");
        }

        // 4. 更新订单状态
        order.setStatus("CANCELLED");
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        // 5. 恢复商品状态为未售出
        OrderItem orderItem = orderItemMapper.selectOne(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        if (orderItem != null) {
            Item item = itemMapper.selectById(orderItem.getItemId());
            if (item != null) {
                item.setStatus(ItemStatus.APPROVED.name());
                item.setUpdatedAt(LocalDateTime.now());
                itemMapper.updateById(item);
            }
        }

        logger.info("订单取消成功，订单ID: {}", orderId);
        return order;
    }

    @Transactional
    public Order confirmOrder(Long orderId, Long userId) {
        logger.info("用户 [{}] 确认收货，订单ID: {}", userId, orderId);

        // 1. 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            logger.warn("订单不存在，ID: {}", orderId);
            throw new IllegalArgumentException("订单不存在");
        }

        // 2. 验证用户身份
        if (!order.getBuyerId().equals(userId)) {
            logger.warn("用户 [{}] 无权确认订单 [{}]", userId, orderId);
            throw new IllegalArgumentException("无权确认该订单");
        }

        // 3. 验证订单状态
        if (!order.getStatus().equals("PENDING")) {
            logger.warn("订单 [{}] 状态为 [{}]，无法确认收货", orderId, order.getStatus());
            throw new IllegalArgumentException("该订单状态无法确认收货");
        }

        // 4. 更新订单状态
        order.setStatus("COMPLETED");
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        logger.info("订单确认收货成功，订单ID: {}", orderId);
        return order;
    }

    public Order getOrderById(Long orderId) {
        return orderMapper.selectDetailById(orderId);
    }

    public List<Order> getOrdersByBuyerId(Long buyerId) {
        return orderMapper.selectByBuyerId(buyerId);
    }

    public List<Order> getOrdersBySellerId(Long sellerId) {
        return orderMapper.selectBySellerId(sellerId);
    }

    private void createChatSession(Long buyerId, Long sellerId, Long itemId) {
        // 检查是否已存在会话
        ChatSession session = chatSessionMapper.selectOne(new LambdaQueryWrapper<ChatSession>()
                .and(wrapper -> wrapper.eq(ChatSession::getUserA, buyerId).eq(ChatSession::getUserB, sellerId))
                .or(wrapper -> wrapper.eq(ChatSession::getUserA, sellerId).eq(ChatSession::getUserB, buyerId)));

        if (session == null) {
            session = new ChatSession();
            session.setUserA(buyerId);
            session.setUserB(sellerId);
            session.setUnreadA(0);
            session.setUnreadB(0);
            session.setCreatedAt(LocalDateTime.now());
            session.setUpdatedAt(LocalDateTime.now());
            chatSessionMapper.insert(session);
            logger.info("创建聊天会话成功，用户A: {}, 用户B: {}", buyerId, sellerId);
        }
    }
}
