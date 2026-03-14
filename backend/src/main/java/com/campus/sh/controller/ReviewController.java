package com.campus.sh.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.sh.common.Result;
import com.campus.sh.entity.Order;
import com.campus.sh.entity.Review;
import com.campus.sh.mapper.OrderMapper;
import com.campus.sh.mapper.ReviewMapper;
import com.campus.sh.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private static final Logger log = LoggerFactory.getLogger(ReviewController.class);
    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;

    public ReviewController(ReviewMapper reviewMapper, OrderMapper orderMapper) {
        this.reviewMapper = reviewMapper;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    @com.campus.sh.annotation.Log(operation = "添加评价", target = "评价")
    public Result addReview(@RequestParam Long orderId, @RequestParam Integer rating, @RequestParam String content) {
        Long userId = SecurityUtils.currentUserId();
        log.info("添加评价请求：userId={}, orderId={}, rating={}", userId, orderId, rating);
        
        // 检查订单是否存在
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            log.info("添加评价失败：订单不存在，orderId={}", orderId);
            return Result.error("订单不存在");
        }
        
        // 检查用户是否为订单的买家
        if (!order.getBuyerId().equals(userId)) {
            log.info("添加评价失败：无权评价该订单，userId={}, orderId={}", userId, orderId);
            return Result.error("无权评价该订单");
        }
        
        // 检查订单状态是否为已完成
        if (!"COMPLETED".equals(order.getStatus())) {
            log.info("添加评价失败：订单未完成，orderId={}, status={}", orderId, order.getStatus());
            return Result.error("订单未完成，无法评价");
        }
        
        // 检查是否已经评价过
        if (reviewMapper.selectByOrderId(orderId) != null) {
            log.info("添加评价失败：订单已评价，orderId={}", orderId);
            return Result.error("订单已评价");
        }
        
        // 添加评价
        Review review = new Review();
        review.setOrderId(orderId);
        review.setBuyerId(userId);
        review.setSellerId(order.getSellerId());
        review.setItemId(order.getOrderItems().get(0).getItemId());
        review.setRating(rating);
        review.setContent(content);
        review.setCreatedAt(LocalDateTime.now());
        reviewMapper.insert(review);
        
        log.info("添加评价成功：userId={}, orderId={}, rating={}", userId, orderId, rating);
        return Result.success("评价成功");
    }

    @GetMapping("/items/{id}")
    public Result getReviewsByItemId(@PathVariable Long id, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        log.info("获取商品评价列表请求：itemId={}, page={}, size={}", id, page, size);
        
        List<Review> reviews = reviewMapper.selectByItemId(id);
        log.info("获取商品评价列表成功：itemId={}, total={}", id, reviews.size());
        return Result.success(reviews);
    }

    @GetMapping("/received")
    public Result getReceivedReviews(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.currentUserId();
        log.info("获取收到的评价列表请求：userId={}, page={}, size={}", userId, page, size);
        
        List<Review> reviews = reviewMapper.selectReceivedByUserId(userId);
        log.info("获取收到的评价列表成功：userId={}, total={}", userId, reviews.size());
        return Result.success(reviews);
    }

    @GetMapping("/given")
    public Result getGivenReviews(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.currentUserId();
        log.info("获取发出的评价列表请求：userId={}, page={}, size={}", userId, page, size);
        
        List<Review> reviews = reviewMapper.selectGivenByUserId(userId);
        log.info("获取发出的评价列表成功：userId={}, total={}", userId, reviews.size());
        return Result.success(reviews);
    }

    @GetMapping("/orders/{id}")
    public Result getReviewByOrderId(@PathVariable Long id) {
        log.info("获取订单评价请求：orderId={}", id);
        
        Review review = reviewMapper.selectByOrderId(id);
        if (review == null) {
            log.info("获取订单评价失败：评价不存在，orderId={}", id);
            return Result.error("评价不存在");
        }
        
        log.info("获取订单评价成功：orderId={}, rating={}", id, review.getRating());
        return Result.success(review);
    }
}
