package com.blindbox.controller;

import com.blindbox.common.Result;
import com.blindbox.entity.Cart;
import com.blindbox.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 购物车控制器
 * 处理购物车的增删改查操作
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 根据用户ID查询购物车列表
     */
    @GetMapping("/list/{userId}")
    public Result findByUserId(@PathVariable Long userId) {
        try {
            return Result.success(cartService.findByUserId(userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping
    public Result add(@RequestBody Cart cart) {
        try {
            cartService.add(cart);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新购物车（修改数量等）
     */
    @PutMapping
    public Result update(@RequestBody Cart cart) {
        try {
            cartService.update(cart);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除购物车记录
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        try {
            cartService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 清空用户购物车
     */
    @DeleteMapping("/clear/{userId}")
    public Result clearByUserId(@PathVariable Long userId) {
        try {
            cartService.clearByUserId(userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
