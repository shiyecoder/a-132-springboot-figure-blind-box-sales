package com.blindbox.service.impl;

import com.blindbox.entity.Product;
import com.blindbox.mapper.ProductMapper;
import com.blindbox.service.ProductService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 商品服务实现类
 */
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    /**
     * 分页查询商品列表
     */
    @Override
    public PageInfo<Product> findAll(int pageNum, int pageSize, String name, Long categoryId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.selectAll(name, categoryId);
        return new PageInfo<>(list);
    }

    /**
     * 根据ID查询商品
     */
    @Override
    public Product findById(Long id) {
        return productMapper.selectById(id);
    }

    /**
     * 新增商品
     */
    @Override
    public void add(Product product) {
        productMapper.insert(product);
    }

    /**
     * 更新商品信息
     */
    @Override
    public void update(Product product) {
        productMapper.updateById(product);
    }

    /**
     * 根据ID删除商品
     */
    @Override
    public void deleteById(Long id) {
        productMapper.deleteById(id);
    }

    /**
     * 统计商品总数
     */
    @Override
    public int countTotal() {
        return productMapper.countTotal();
    }

    /**
     * 按分类统计销售额
     */
    @Override
    public List<Map<String, Object>> selectCategorySales() {
        return productMapper.selectCategorySales();
    }

    /**
     * 查询销量排名前N的商品
     */
    @Override
    public List<Map<String, Object>> selectTopSales(int limit) {
        return productMapper.selectTopSales(limit);
    }
}
