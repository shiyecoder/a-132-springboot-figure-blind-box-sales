package com.blindbox.service.impl;

import com.blindbox.entity.*;
import com.blindbox.mapper.*;
import com.blindbox.service.BlindBoxSeriesService;
import com.blindbox.service.OrdersService;
import com.blindbox.service.SysUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 盲盒系列服务实现类
 */
@Service
public class BlindBoxSeriesServiceImpl implements BlindBoxSeriesService {

    @Autowired
    private BlindBoxSeriesMapper blindBoxSeriesMapper;

    @Autowired
    private BlindBoxProductMapper blindBoxProductMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private OrdersService ordersService;

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private com.blindbox.service.AddressService addressService;

    /**
     * 分页查询盲盒系列列表
     */
    @Override
    public PageInfo<BlindBoxSeries> findAll(int pageNum, int pageSize, String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<BlindBoxSeries> list = blindBoxSeriesMapper.selectAll(name);
        return new PageInfo<>(list);
    }

    /**
     * 根据ID查询盲盒系列（包含关联商品及配置信息）
     */
    @Override
    public BlindBoxSeries findById(Long id) {
        BlindBoxSeries series = blindBoxSeriesMapper.selectById(id);
        if (series != null) {
            List<Product> products = productMapper.selectBySeriesId(id);
            series.setProducts(products);
            List<BlindBoxProduct> boxProducts = blindBoxProductMapper.selectBySeriesId(id);
            series.setBoxProducts(boxProducts);
        }
        return series;
    }

    /**
     * 新增盲盒系列
     */
    @Override
    public void add(BlindBoxSeries series) {
        blindBoxSeriesMapper.insert(series);
    }

    /**
     * 更新盲盒系列信息
     */
    @Override
    public void update(BlindBoxSeries series) {
        blindBoxSeriesMapper.updateById(series);
    }

    /**
     * 根据ID删除盲盒系列
     */
    @Override
    public void deleteById(Long id) {
        blindBoxSeriesMapper.deleteById(id);
        blindBoxProductMapper.deleteBySeriesId(id);
    }

    /**
     * 查询所有上架的盲盒系列（status=1）
     */
    @Override
    public List<BlindBoxSeries> findAllActive() {
        List<BlindBoxSeries> allSeries = blindBoxSeriesMapper.selectAll(null);
        return allSeries.stream()
                .filter(s -> s.getStatus() != null && s.getStatus() == 1)
                .collect(Collectors.toList());
    }

    /**
     * 保存盲盒系列关联的商品（先删除旧关联，再插入新关联）
     */
    @Override
    public void saveProducts(Long seriesId, List<BlindBoxProduct> products) {
        blindBoxProductMapper.deleteBySeriesId(seriesId);
        if (products != null && !products.isEmpty()) {
            for (BlindBoxProduct product : products) {
                product.setSeriesId(seriesId);
                blindBoxProductMapper.insert(product);
            }
        }
    }

    /**
     * 盲盒抽奖（验证支付密码、扣减余额、创建订单、根据概率随机抽取商品）
     */
    @Override
    @Transactional
    public Product drawBlindBox(Long seriesId, Long userId, String payPassword, Long addressId) {
        BlindBoxSeries series = blindBoxSeriesMapper.selectById(seriesId);
        if (series == null) {
            throw new RuntimeException("盲盒系列不存在");
        }
        if (series.getStatus() == null || series.getStatus() != 1) {
            throw new RuntimeException("该盲盒系列已下架");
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

        BigDecimal price = series.getPrice();
        if (user.getBalance() == null || user.getBalance().compareTo(price) < 0) {
            throw new RuntimeException("余额不足，请先充值");
        }

        int affected = sysUserMapper.deductBalance(userId, price);
        if (affected == 0) {
            throw new RuntimeException("扣款失败，余额不足");
        }

        List<BlindBoxProduct> bpList = blindBoxProductMapper.selectBySeriesId(seriesId);
        if (bpList == null || bpList.isEmpty()) {
            throw new RuntimeException("该盲盒系列暂无商品");
        }

        // 计算概率总和（兼容存入百分比 25.00 或小数 0.25 两种情况）
        double totalProb = 0;
        for (BlindBoxProduct bp : bpList) {
            totalProb += bp.getProbability().doubleValue();
        }
        if (totalProb <= 0) {
            throw new RuntimeException("该盲盒系列概率配置异常");
        }

        // 在 [0, totalProb) 之间随机，与累积概率比较，确保每件商品都有真实命中机会
        Product drawnProduct;
        double random = Math.random() * totalProb;
        double cumulative = 0;
        Product found = null;
        for (BlindBoxProduct bp : bpList) {
            cumulative += bp.getProbability().doubleValue();
            if (random < cumulative) {
                found = productMapper.selectById(bp.getProductId());
                break;
            }
        }
        if (found == null) {
            BlindBoxProduct last = bpList.get(bpList.size() - 1);
            found = productMapper.selectById(last.getProductId());
        }
        drawnProduct = found;

        // 收货地址（必选）：收到盲盒后需要发货到指定地址
        if (addressId == null) {
            throw new RuntimeException("请选择收货地址");
        }
        Address addr = addressService.findById(addressId);
        if (addr == null || !userId.equals(addr.getUserId())) {
            throw new RuntimeException("收货地址不存在");
        }

        Orders order = new Orders();
        order.setUserId(userId);
        order.setTotalAmount(price);
        order.setPayMethod("balance");
        order.setReceiver(addr.getReceiver());
        order.setPhone(addr.getPhone());
        order.setAddress(addr.getProvince() + addr.getCity() + addr.getDistrict() + addr.getDetail());
        order.setRemark("盲盒抽取：" + series.getName() + " → " + drawnProduct.getName());

        OrderDetail detail = new OrderDetail();
        detail.setProductId(drawnProduct.getId());
        detail.setQuantity(1);
        detail.setPrice(price);
        detail.setProductName(drawnProduct.getName());
        detail.setProductImage(drawnProduct.getImage());

        List<OrderDetail> details = new ArrayList<>();
        details.add(detail);
        ordersService.createOrder(order, details);

        order.setStatus(1);
        order.setPayTime(new java.util.Date());
        ordersMapper.updateById(order);

        return drawnProduct;
    }
}
