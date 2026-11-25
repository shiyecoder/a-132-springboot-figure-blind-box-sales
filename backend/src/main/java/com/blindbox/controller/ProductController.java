package com.blindbox.controller;

import com.blindbox.common.Result;
import com.blindbox.entity.Product;
import com.blindbox.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商品控制器
 * 处理商品的增删改查、销量统计等操作
 */
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 分页查询商品列表
     */
    @GetMapping("/page")
    public Result findAll(@RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize,
                          @RequestParam(required = false) String name,
                          @RequestParam(required = false) Long categoryId) {
        try {
            return Result.success(productService.findAll(pageNum, pageSize, name, categoryId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询商品
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        try {
            return Result.success(productService.findById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增商品
     */
    @PostMapping
    public Result add(@RequestBody Product product) {
        try {
            productService.add(product);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新商品
     */
    @PutMapping
    public Result update(@RequestBody Product product) {
        try {
            productService.update(product);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除商品
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        try {
            productService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 统计商品总数
     */
    @GetMapping("/count")
    public Result countTotal() {
        try {
            return Result.success(productService.countTotal());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按分类统计销售额
     */
    @GetMapping("/categorySales")
    public Result getCategorySales() {
        try {
            return Result.success(productService.selectCategorySales());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询销量排行榜
     */
    @GetMapping("/topSales")
    public Result getTopSales(@RequestParam(defaultValue = "5") int limit) {
        try {
            return Result.success(productService.selectTopSales(limit));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
