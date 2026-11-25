package com.blindbox.mapper;

import com.blindbox.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 商品Mapper接口
 */
@Mapper
public interface ProductMapper {

    /**
     * 查询所有商品（根据名称模糊搜索，根据分类ID筛选）
     */
    List<Product> selectAll(@Param("name") String name, @Param("categoryId") Long categoryId);

    /**
     * 根据ID查询商品
     */
    Product selectById(Long id);

    /**
     * 新增商品
     */
    int insert(Product product);

    /**
     * 根据ID更新商品
     */
    int updateById(Product product);

    /**
     * 根据ID删除商品
     */
    int deleteById(Long id);

    /**
     * 统计商品总数
     */
    int countTotal();

    /**
     * 根据盲盒系列ID查询关联商品
     */
    List<Product> selectBySeriesId(Long seriesId);

    /**
     * 按分类统计销售额
     */
    List<Map<String, Object>> selectCategorySales();

    /**
     * 查询销量排名前N的商品
     */
    List<Map<String, Object>> selectTopSales(@Param("limit") int limit);

    /**
     * 减少商品库存
     */
    int updateStock(@Param("id") Long id, @Param("quantity") int quantity);

    /**
     * 增加商品销量
     */
    int updateSales(@Param("id") Long id, @Param("quantity") int quantity);

    /**
     * 恢复商品库存（取消订单时）
     */
    int restoreStock(@Param("id") Long id, @Param("quantity") int quantity);
}
