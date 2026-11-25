package com.blindbox.service;

import com.blindbox.entity.BlindBoxProduct;
import com.blindbox.entity.BlindBoxSeries;
import com.blindbox.entity.Product;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * 盲盒系列服务接口
 */
public interface BlindBoxSeriesService {

    /**
     * 分页查询盲盒系列列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param name 系列名称（模糊搜索）
     * @return 分页结果
     */
    PageInfo<BlindBoxSeries> findAll(int pageNum, int pageSize, String name);

    /**
     * 根据ID查询盲盒系列（包含关联商品）
     * @param id 系列ID
     * @return 盲盒系列信息
     */
    BlindBoxSeries findById(Long id);

    /**
     * 新增盲盒系列
     * @param series 盲盒系列信息
     */
    void add(BlindBoxSeries series);

    /**
     * 更新盲盒系列信息
     * @param series 盲盒系列信息
     */
    void update(BlindBoxSeries series);

    /**
     * 根据ID删除盲盒系列
     * @param id 系列ID
     */
    void deleteById(Long id);

    /**
     * 查询所有上架的盲盒系列（前端展示用）
     * @return 上架的盲盒系列列表
     */
    List<BlindBoxSeries> findAllActive();

    /**
     * 保存盲盒系列关联的商品
     * @param seriesId 系列ID
     * @param products 关联商品列表
     */
    void saveProducts(Long seriesId, List<BlindBoxProduct> products);

    /**
     * 盲盒抽奖（根据概率随机抽取商品，扣减余额，生成订单）
     * @param seriesId 系列ID
     * @param userId 用户ID
     * @param payPassword 支付密码
     * @return 抽中的商品
     */
    Product drawBlindBox(Long seriesId, Long userId, String payPassword, Long addressId);
}
