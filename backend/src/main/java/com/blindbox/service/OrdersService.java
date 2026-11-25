package com.blindbox.service;

import com.blindbox.entity.OrderDetail;
import com.blindbox.entity.Orders;
import com.github.pagehelper.PageInfo;

import java.util.List;
import java.util.Map;

/**
 * 订单服务接口
 */
public interface OrdersService {

    /**
     * 分页查询订单列表（包含订单明细）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param orderNo 订单编号
     * @param status 订单状态
     * @param userId 用户ID
     * @return 分页结果
     */
    PageInfo<Orders> findAll(int pageNum, int pageSize, String orderNo, Integer status, Long userId);

    /**
     * 根据ID查询订单（包含订单明细）
     * @param id 订单ID
     * @return 订单信息
     */
    Orders findById(Long id);

    /**
     * 创建订单（从Map解析参数，生成订单及明细）
     * @param params 包含userId、addressId、remark、items、totalAmount
     * @return 创建的订单
     */
    Orders create(Map<String, Object> params);

    /**
     * 创建订单（生成订单编号，保存订单及明细，更新商品库存和销量）
     * @param order 订单信息
     * @param details 订单明细列表
     */
    void createOrder(Orders order, List<OrderDetail> details);

    /**
     * 订单支付（验证支付密码，扣减余额）
     * @param id 订单ID
     * @param userId 用户ID
     * @param payPassword 支付密码
     * @param payMethod 支付方式
     */
    void pay(Long id, Long userId, String payPassword, String payMethod);

    /**
     * 订单发货（含快递信息）
     * @param id 订单ID
     * @param expressCompany 快递公司
     * @param expressNo 快递单号
     */
    void deliver(Long id, String expressCompany, String expressNo);

    /**
     * 确认收货/完成订单
     * @param id 订单ID
     */
    void finish(Long id);

    /**
     * 取消订单
     * @param id 订单ID
     */
    void cancel(Long id);

    /**
     * 根据ID删除订单
     * @param id 订单ID
     */
    void deleteById(Long id);

    /**
     * 统计订单总数
     * @return 订单总数
     */
    int countTotal();

    /**
     * 统计已支付订单的总金额
     * @return 总金额统计结果
     */
    Map<String, Object> sumTotalAmount();

    /**
     * 按日期统计最近N天每天的订单数量
     * @param days 天数
     * @return 统计结果
     */
    List<Map<String, Object>> countByDate(int days);

    /**
     * 按日期统计最近N天每天的销售金额
     * @param days 天数
     * @return 统计结果
     */
    List<Map<String, Object>> salesByDate(int days);

    /**
     * 按订单状态统计数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByStatus();
}
