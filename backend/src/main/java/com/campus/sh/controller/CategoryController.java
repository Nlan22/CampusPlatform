package com.campus.sh.controller;

import com.campus.sh.common.Result;
import com.campus.sh.entity.Category;
import com.campus.sh.mapper.CategoryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 分类控制器，处理分类的查询请求
 */
@RestController
@RequestMapping("/categories")
public class CategoryController {

    private static final Logger log = LoggerFactory.getLogger(CategoryController.class);
    
    private final CategoryMapper categoryMapper;

    /**
     * 构造函数，注入分类mapper
     * @param categoryMapper 分类mapper
     */
    public CategoryController(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    /**
     * 查询所有分类接口
     * @return 分类列表
     */
    @GetMapping
    public Result list() {
        log.info("查询所有分类请求");
        try {
            List<Category> categories = categoryMapper.selectList(null);
            log.info("查询所有分类成功：total={}, categories={}", categories.size(), categories);
            return Result.success(categories);
        } catch (Exception e) {
            log.error("查询分类失败：{}", e.getMessage(), e);
            return Result.error("查询分类失败：" + e.getMessage());
        }
    }
}
