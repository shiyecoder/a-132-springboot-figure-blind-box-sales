package com.blindbox.mapper;

import com.blindbox.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品分类Mapper接口
 */
@Mapper
public interface CategoryMapper {

    /**
     * 查询所有分类（根据名称模糊搜索）
     */
    List<Category> selectAll(@Param("name") String name);

    /**
     * 根据ID查询分类
     */
    Category selectById(Long id);

    /**
     * 新增分类
     */
    int insert(Category category);

    /**
     * 根据ID更新分类
     */
    int updateById(Category category);

    /**
     * 根据ID删除分类
     */
    int deleteById(Long id);
}
