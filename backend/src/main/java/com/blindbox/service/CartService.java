package com.blindbox.service;

import com.blindbox.entity.Cart;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService {

    /**
     * 根据用户ID查询购物车列表
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<Cart> findByUserId(Long userId);

    /**
     * 添加商品到购物车（如果同一商品已存在则增加数量）
     * @param cart 购物车信息
     */
    void add(Cart cart);

    /**
     * 更新购物车商品数量
     * @param cart 购物车信息
     */
    void update(Cart cart);

    /**
     * 根据ID删除购物车记录
     * @param id 购物车记录ID
     */
    void deleteById(Long id);

    /**
     * 根据用户ID清空购物车
     * @param userId 用户ID
     */
    void clearByUserId(Long userId);
}
