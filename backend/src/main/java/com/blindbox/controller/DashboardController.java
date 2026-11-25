package com.blindbox.controller;

import com.blindbox.common.Result;
import com.blindbox.service.OrdersService;
import com.blindbox.service.ProductService;
import com.blindbox.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 仪表盘控制器
 * 提供首页统计数据，包括用户数、商品数、订单数、销售额等
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrdersService ordersService;

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/statistics")
    public Result getStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("userCount", sysUserService.countTotal());
            statistics.put("productCount", productService.countTotal());
            statistics.put("orderCount", ordersService.countTotal());
            statistics.put("totalAmount", ordersService.sumTotalAmount());
            statistics.put("recentSales", ordersService.salesByDate(7));
            statistics.put("recentOrders", ordersService.countByDate(7));
            statistics.put("userGrowth", sysUserService.countByDate(7));
            statistics.put("categorySales", productService.selectCategorySales());
            statistics.put("topProducts", productService.selectTopSales(5));
            statistics.put("orderStatus", ordersService.countByStatus());
            return Result.success(statistics);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
