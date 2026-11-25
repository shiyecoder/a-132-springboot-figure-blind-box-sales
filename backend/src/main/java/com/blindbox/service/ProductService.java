package com.blindbox.service;

import com.blindbox.entity.Product;
import com.github.pagehelper.PageInfo;

import java.util.List;
import java.util.Map;

/**
 * 商品服务接口
 */
public interface ProductService {

    /**
     * 分页查询商品列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param name 商品名称（模糊搜索）
     * @param categoryId 分类ID
     * @return 分页结果
     */
    PageInfo<Product> findAll(int pageNum, int pageSize, String name, Long categoryId);

    /**
     * 根据ID查询商品
     * @param id 商品ID
     * @return 商品信息
     */
    Product findById(Long id);

    /**
     * 新增商品
     * @param product 商品信息
     */
    void add(Product product);

    /**
     * 更新商品信息
     * @param product 商品信息
     */
    void update(Product product);

    /**
     * 根据ID删除商品
     * @param id 商品ID
     */
    void deleteById(Long id);

    /**
     * 统计商品总数
     * @return 商品总数
     */
    int countTotal();

    /**
     * 按分类统计销售额
     * @return 统计结果
     */
    List<Map<String, Object>> selectCategorySales();

    /**
     * 查询销量排名前N的商品
     * @param limit 数量限制
     * @return 排名列表
     */
    List<Map<String, Object>> selectTopSales(int limit);
}
