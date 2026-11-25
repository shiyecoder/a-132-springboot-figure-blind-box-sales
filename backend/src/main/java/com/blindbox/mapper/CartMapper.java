package com.blindbox.mapper;

import com.blindbox.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车Mapper接口
 */
@Mapper
public interface CartMapper {

    /**
     * 根据用户ID查询购物车列表
     */
    List<Cart> selectByUserId(Long userId);

    /**
     * 根据ID查询购物车记录
     */
    Cart selectById(Long id);

    /**
     * 根据用户ID和商品ID查询购物车记录
     */
    Cart selectByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    /**
     * 新增购物车记录
     */
    int insert(Cart cart);

    /**
     * 根据ID更新购物车记录
     */
    int updateById(Cart cart);

    /**
     * 根据ID删除购物车记录
     */
    int deleteById(Long id);

    /**
     * 根据用户ID清空购物车
     */
    int deleteByUserId(Long userId);
}
