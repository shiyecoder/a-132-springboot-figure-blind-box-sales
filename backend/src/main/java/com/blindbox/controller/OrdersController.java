package com.blindbox.controller;

import com.blindbox.common.Result;
import com.blindbox.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 订单控制器
 * 处理订单的创建、支付、发货、完成、取消及统计等操作
 */
@RestController
@RequestMapping("/api/order")
public class OrdersController {

    @Autowired
    private OrdersService ordersService;

    /**
     * 分页查询订单列表
     */
    @GetMapping("/page")
    public Result findAll(@RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize,
                          @RequestParam(required = false) String orderNo,
                          @RequestParam(required = false) Integer status,
                          @RequestParam(required = false) Long userId) {
        try {
            return Result.success(ordersService.findAll(pageNum, pageSize, orderNo, status, userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询订单详情
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        try {
            return Result.success(ordersService.findById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建订单
     */
    @PostMapping
    public Result create(@RequestBody Map<String, Object> params) {
        try {
            return Result.success(ordersService.create(params));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 订单支付（传入userId、payPassword、payMethod）
     */
    @PutMapping("/pay/{id}")
    public Result pay(@PathVariable Long id, @RequestBody Map<String, String> params) {
        try {
            Long userId = Long.parseLong(params.get("userId"));
            String payPassword = params.get("payPassword");
            String payMethod = params.get("payMethod");
            ordersService.pay(id, userId, payPassword, payMethod);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 订单发货（传入expressCompany、expressNo）
     */
    @PutMapping("/deliver/{id}")
    public Result deliver(@PathVariable Long id, @RequestBody Map<String, String> params) {
        try {
            String expressCompany = params.get("expressCompany");
            String expressNo = params.get("expressNo");
            ordersService.deliver(id, expressCompany, expressNo);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 确认收货/完成订单
     */
    @PutMapping("/finish/{id}")
    public Result finish(@PathVariable Long id) {
        try {
            ordersService.finish(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @PutMapping("/cancel/{id}")
    public Result cancel(@PathVariable Long id) {
        try {
            ordersService.cancel(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除订单
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        try {
            ordersService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 统计订单总数
     */
    @GetMapping("/count")
    public Result countTotal() {
        try {
            return Result.success(ordersService.countTotal());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 统计订单总金额
     */
    @GetMapping("/sumAmount")
    public Result sumTotalAmount() {
        try {
            return Result.success(ordersService.sumTotalAmount());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按日期统计订单数量（近N天）
     */
    @GetMapping("/countByDate")
    public Result countByDate(@RequestParam(defaultValue = "7") int days) {
        try {
            return Result.success(ordersService.countByDate(days));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按日期统计销售额（近N天）
     */
    @GetMapping("/salesByDate")
    public Result salesByDate(@RequestParam(defaultValue = "7") int days) {
        try {
            return Result.success(ordersService.salesByDate(days));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按状态统计订单数量
     */
    @GetMapping("/countByStatus")
    public Result countByStatus() {
        try {
            return Result.success(ordersService.countByStatus());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
