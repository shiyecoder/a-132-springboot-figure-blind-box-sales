package com.blindbox.mapper;

import com.blindbox.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrdersMapper {

    /**
     * 查询所有订单（根据订单号、状态、用户ID筛选）
     */
    List<Orders> selectAll(@Param("orderNo") String orderNo, @Param("status") Integer status, @Param("userId") Long userId);

    /**
     * 根据ID查询订单
     */
    Orders selectById(Long id);

    /**
     * 新增订单
     */
    int insert(Orders order);

    /**
     * 根据ID更新订单
     */
    int updateById(Orders order);

    /**
     * 根据ID删除订单
     */
    int deleteById(Long id);

    /**
     * 统计订单总数
     */
    int countTotal();

    /**
     * 统计已支付订单的总金额
     */
    Map<String, Object> sumTotalAmount();

    /**
     * 按日期统计最近N天每天的订单数量
     */
    List<Map<String, Object>> countByDate(@Param("days") int days);

    /**
     * 按日期统计最近N天每天的销售金额
     */
    List<Map<String, Object>> salesByDate(@Param("days") int days);

    /**
     * 按订单状态统计数量
     */
    List<Map<String, Object>> countByStatus();
}
