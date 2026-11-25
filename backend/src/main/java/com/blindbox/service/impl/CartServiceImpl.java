package com.blindbox.service.impl;

import com.blindbox.entity.Cart;
import com.blindbox.mapper.CartMapper;
import com.blindbox.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 购物车服务实现类
 */
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    /**
     * 根据用户ID查询购物车列表
     */
    @Override
    public List<Cart> findByUserId(Long userId) {
        return cartMapper.selectByUserId(userId);
    }

    /**
     * 添加商品到购物车（如果同一商品已存在则增加数量）
     */
    @Override
    public void add(Cart cart) {
        Cart existCart = cartMapper.selectByUserAndProduct(cart.getUserId(), cart.getProductId());
        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + cart.getQuantity());
            cartMapper.updateById(existCart);
        } else {
            cartMapper.insert(cart);
        }
    }

    /**
     * 更新购物车商品数量
     */
    @Override
    public void update(Cart cart) {
        cartMapper.updateById(cart);
    }

    /**
     * 根据ID删除购物车记录
     */
    @Override
    public void deleteById(Long id) {
        cartMapper.deleteById(id);
    }

    /**
     * 根据用户ID清空购物车
     */
    @Override
    public void clearByUserId(Long userId) {
        cartMapper.deleteByUserId(userId);
    }
}
