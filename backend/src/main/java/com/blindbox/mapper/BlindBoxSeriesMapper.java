package com.blindbox.mapper;

import com.blindbox.entity.BlindBoxSeries;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 盲盒系列Mapper接口
 */
@Mapper
public interface BlindBoxSeriesMapper {

    /**
     * 查询所有盲盒系列（根据名称模糊搜索）
     */
    List<BlindBoxSeries> selectAll(@Param("name") String name);

    /**
     * 根据ID查询盲盒系列
     */
    BlindBoxSeries selectById(Long id);

    /**
     * 新增盲盒系列
     */
    int insert(BlindBoxSeries series);

    /**
     * 根据ID更新盲盒系列
     */
    int updateById(BlindBoxSeries series);

    /**
     * 根据ID删除盲盒系列
     */
    int deleteById(Long id);
}
