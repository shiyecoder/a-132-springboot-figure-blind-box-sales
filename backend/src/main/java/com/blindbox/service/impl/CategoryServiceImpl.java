package com.blindbox.service.impl;

import com.blindbox.entity.Category;
import com.blindbox.mapper.CategoryMapper;
import com.blindbox.service.CategoryService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品分类服务实现类
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 分页查询分类列表
     */
    @Override
    public PageInfo<Category> findAll(int pageNum, int pageSize, String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<Category> list = categoryMapper.selectAll(name);
        return new PageInfo<>(list);
    }

    /**
     * 查询所有分类（不分页，用于下拉选择）
     */
    @Override
    public List<Category> findAllList() {
        return categoryMapper.selectAll(null);
    }

    /**
     * 根据ID查询分类
     */
    @Override
    public Category findById(Long id) {
        return categoryMapper.selectById(id);
    }

    /**
     * 新增分类
     */
    @Override
    public void add(Category category) {
        categoryMapper.insert(category);
    }

    /**
     * 更新分类信息
     */
    @Override
    public void update(Category category) {
        categoryMapper.updateById(category);
    }

    /**
     * 根据ID删除分类
     */
    @Override
    public void deleteById(Long id) {
        categoryMapper.deleteById(id);
    }
}
