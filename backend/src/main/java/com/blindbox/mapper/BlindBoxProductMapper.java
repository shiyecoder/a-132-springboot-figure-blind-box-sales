package com.blindbox.mapper;

import com.blindbox.entity.BlindBoxProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 盲盒商品关联Mapper接口
 */
@Mapper
public interface BlindBoxProductMapper {

    /**
     * 根据系列ID查询关联商品（含商品名称、图片）
     */
    List<BlindBoxProduct> selectBySeriesId(@Param("seriesId") Long seriesId);

    /**
     * 新增盲盒商品关联
     */
    int insert(BlindBoxProduct bp);

    /**
     * 根据系列ID删除关联记录
     */
    int deleteBySeriesId(Long seriesId);
}
