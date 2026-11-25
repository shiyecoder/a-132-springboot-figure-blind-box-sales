package com.blindbox.mapper;

import com.blindbox.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 订单明细Mapper接口
 */
@Mapper
public interface OrderDetailMapper {

    /**
     * 根据订单ID查询订单明细列表
     */
    List<OrderDetail> selectByOrderId(Long orderId);

    /**
     * 新增订单明细
     */
    int insert(OrderDetail detail);

    /**
     * 根据订单ID删除订单明细
     */
    int deleteByOrderId(Long orderId);
}
