package com.blindbox.service.impl;

import com.blindbox.entity.OrderDetail;
import com.blindbox.entity.Orders;
import com.blindbox.entity.Product;
import com.blindbox.entity.SysUser;
import com.blindbox.mapper.OrderDetailMapper;
import com.blindbox.mapper.OrdersMapper;
import com.blindbox.mapper.ProductMapper;
import com.blindbox.mapper.SysUserMapper;
import com.blindbox.service.AddressService;
import com.blindbox.service.OrdersService;
import com.blindbox.service.SysUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blindbox.entity.Address;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 订单服务实现类
 */
@Service
public class OrdersServiceImpl implements OrdersService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private AddressService addressService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysUserService sysUserService;

    /**
     * 从Map参数创建订单（前端传入userId、addressId、remark、items）
     * 服务端根据商品实际价格计算总金额，防止客户端篡改
     */
    @Override
    @Transactional
    public Orders create(Map<String, Object> params) {
        Long userId = Long.parseLong(params.get("userId").toString());
        Long addressId = Long.parseLong(params.get("addressId").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";

        Address addr = addressService.findById(addressId);
        if (addr == null) {
            throw new RuntimeException("收货地址不存在");
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");
        if (items == null || items.isEmpty()) {
            throw new RuntimeException("订单商品不能为空");
        }

        List<OrderDetail> details = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Map<String, Object> item : items) {
            Long productId = Long.parseLong(item.get("productId").toString());
            Integer quantity = Integer.parseInt(item.get("quantity").toString());

            Product product = productMapper.selectById(productId);
            if (product == null) {
                throw new RuntimeException("商品不存在");
            }
            if (product.getStock() < quantity) {
                throw new RuntimeException("商品【" + product.getName() + "】库存不足");
            }

            OrderDetail detail = new OrderDetail();
            detail.setProductId(productId);
            detail.setQuantity(quantity);
            detail.setPrice(product.getPrice());
            detail.setProductName(product.getName());
            detail.setProductImage(product.getImage());
            details.add(detail);

            totalAmount = totalAmount.add(product.getPrice().multiply(new BigDecimal(quantity)));
        }

        Orders order = new Orders();
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setRemark(remark);
        order.setReceiver(addr.getReceiver());
        order.setPhone(addr.getPhone());
        order.setAddress(addr.getProvince() + addr.getCity() + addr.getDistrict() + addr.getDetail());

        createOrder(order, details);
        return order;
    }

    /**
     * 分页查询订单列表（包含订单明细）
     */
    @Override
    public PageInfo<Orders> findAll(int pageNum, int pageSize, String orderNo, Integer status, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.selectAll(orderNo, status, userId);
        for (Orders order : list) {
            List<OrderDetail> details = orderDetailMapper.selectByOrderId(order.getId());
            order.setDetails(details);
        }
        return new PageInfo<>(list);
    }

    /**
     * 根据ID查询订单（包含订单明细）
     */
    @Override
    public Orders findById(Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order != null) {
            List<OrderDetail> details = orderDetailMapper.selectByOrderId(id);
            order.setDetails(details);
        }
        return order;
    }

    /**
     * 创建订单（生成订单编号，保存订单及明细，更新商品库存和销量）
     */
    @Override
    public void createOrder(Orders order, List<OrderDetail> details) {
        String orderNo = "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4);
        order.setOrderNo(orderNo);
        order.setStatus(0);
        ordersMapper.insert(order);
        if (details != null && !details.isEmpty()) {
            for (OrderDetail detail : details) {
                detail.setOrderId(order.getId());
                orderDetailMapper.insert(detail);
                int affected = productMapper.updateStock(detail.getProductId(), detail.getQuantity());
                if (affected == 0) {
                    throw new RuntimeException("商品【" + detail.getProductName() + "】库存不足");
                }
                productMapper.updateSales(detail.getProductId(), detail.getQuantity());
            }
        }
    }

    /**
     * 订单支付（验证支付密码，扣减余额，记录支付方式和支付时间）
     */
    @Override
    @Transactional
    public void pay(Long id, Long userId, String payPassword, String payMethod) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("当前订单状态不允许支付");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (user.getPayPassword() == null || user.getPayPassword().isEmpty()) {
            throw new RuntimeException("请先设置支付密码");
        }
        if (!sysUserService.verifyPayPassword(userId, payPassword)) {
            throw new RuntimeException("支付密码错误");
        }

        if (user.getBalance() == null || user.getBalance().compareTo(order.getTotalAmount()) < 0) {
            throw new RuntimeException("余额不足，请先充值");
        }
        int affected = sysUserMapper.deductBalance(userId, order.getTotalAmount());
        if (affected == 0) {
            throw new RuntimeException("扣款失败，余额不足");
        }

        order.setStatus(1);
        order.setPayTime(new Date());
        order.setPayMethod(payMethod != null ? payMethod : "balance");
        ordersMapper.updateById(order);
    }

    /**
     * 订单发货（含快递公司和快递单号）
     */
    @Override
    public void deliver(Long id, String expressCompany, String expressNo) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("当前订单状态不允许发货");
        }
        if (expressCompany == null || expressCompany.trim().isEmpty()) {
            throw new RuntimeException("请选择快递公司");
        }
        if (expressNo == null || expressNo.trim().isEmpty()) {
            throw new RuntimeException("请输入快递单号");
        }
        order.setStatus(2);
        order.setDeliverTime(new Date());
        order.setExpressCompany(expressCompany);
        order.setExpressNo(expressNo);
        ordersMapper.updateById(order);
    }

    /**
     * 确认收货/完成订单（设置状态为已完成，记录完成时间）
     */
    @Override
    public void finish(Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new RuntimeException("当前订单状态不允许确认收货");
        }
        order.setStatus(3);
        order.setFinishTime(new Date());
        ordersMapper.updateById(order);
    }

    /**
     * 取消订单（待付款/已付款状态可取消，恢复库存和销量，已付款的退还余额）
     */
    @Override
    @Transactional
    public void cancel(Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new RuntimeException("当前订单状态不允许取消");
        }

        List<OrderDetail> details = orderDetailMapper.selectByOrderId(id);
        for (OrderDetail detail : details) {
            productMapper.restoreStock(detail.getProductId(), detail.getQuantity());
            productMapper.updateSales(detail.getProductId(), -detail.getQuantity());
        }

        if (order.getStatus() == 1) {
            sysUserMapper.addBalance(order.getUserId(), order.getTotalAmount());
        }

        order.setStatus(4);
        ordersMapper.updateById(order);
    }

    /**
     * 根据ID删除订单
     */
    @Override
    public void deleteById(Long id) {
        ordersMapper.deleteById(id);
        orderDetailMapper.deleteByOrderId(id);
    }

    /**
     * 统计订单总数
     */
    @Override
    public int countTotal() {
        return ordersMapper.countTotal();
    }

    /**
     * 统计已支付订单的总金额
     */
    @Override
    public Map<String, Object> sumTotalAmount() {
        return ordersMapper.sumTotalAmount();
    }

    /**
     * 按日期统计最近N天每天的订单数量
     */
    @Override
    public List<Map<String, Object>> countByDate(int days) {
        return ordersMapper.countByDate(days);
    }

    /**
     * 按日期统计最近N天每天的销售金额
     */
    @Override
    public List<Map<String, Object>> salesByDate(int days) {
        return ordersMapper.salesByDate(days);
    }

    /**
     * 按订单状态统计数量
     */
    @Override
    public List<Map<String, Object>> countByStatus() {
        return ordersMapper.countByStatus();
    }
}
