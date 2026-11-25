package com.blindbox.service;

import com.blindbox.entity.Category;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * 商品分类服务接口
 */
public interface CategoryService {

    /**
     * 分页查询分类列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param name 分类名称（模糊搜索）
     * @return 分页结果
     */
    PageInfo<Category> findAll(int pageNum, int pageSize, String name);

    /**
     * 查询所有分类（不分页，用于下拉选择）
     * @return 分类列表
     */
    List<Category> findAllList();

    /**
     * 根据ID查询分类
     * @param id 分类ID
     * @return 分类信息
     */
    Category findById(Long id);

    /**
     * 新增分类
     * @param category 分类信息
     */
    void add(Category category);

    /**
     * 更新分类信息
     * @param category 分类信息
     */
    void update(Category category);

    /**
     * 根据ID删除分类
     * @param id 分类ID
     */
    void deleteById(Long id);
}
