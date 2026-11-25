package com.blindbox.controller;

import com.blindbox.common.Result;
import com.blindbox.entity.Category;
import com.blindbox.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商品分类控制器
 * 处理分类的增删改查操作
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 分页查询分类列表
     */
    @GetMapping("/page")
    public Result findAll(@RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize,
                          @RequestParam(required = false) String name) {
        try {
            return Result.success(categoryService.findAll(pageNum, pageSize, name));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询所有分类（不分页，用于下拉选择）
     */
    @GetMapping("/list")
    public Result findAllList() {
        try {
            return Result.success(categoryService.findAllList());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询分类
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        try {
            return Result.success(categoryService.findById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增分类
     */
    @PostMapping
    public Result add(@RequestBody Category category) {
        try {
            categoryService.add(category);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新分类
     */
    @PutMapping
    public Result update(@RequestBody Category category) {
        try {
            categoryService.update(category);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除分类
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        try {
            categoryService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
