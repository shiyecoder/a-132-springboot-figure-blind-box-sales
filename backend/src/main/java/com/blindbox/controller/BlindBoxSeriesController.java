package com.blindbox.controller;

import com.blindbox.common.Result;
import com.blindbox.entity.BlindBoxSeries;
import com.blindbox.service.BlindBoxSeriesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 盲盒系列控制器
 * 处理盲盒系列管理、商品关联、抽盒等操作
 */
@RestController
@RequestMapping("/api/blindbox")
public class BlindBoxSeriesController {

    @Autowired
    private BlindBoxSeriesService blindBoxSeriesService;

    /**
     * 分页查询盲盒系列列表
     */
    @GetMapping("/page")
    public Result findAll(@RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize,
                          @RequestParam(required = false) String name) {
        try {
            return Result.success(blindBoxSeriesService.findAll(pageNum, pageSize, name));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询盲盒系列（包含关联商品）
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        try {
            return Result.success(blindBoxSeriesService.findById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增盲盒系列
     */
    @PostMapping
    public Result add(@RequestBody BlindBoxSeries series) {
        try {
            blindBoxSeriesService.add(series);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新盲盒系列
     */
    @PutMapping
    public Result update(@RequestBody BlindBoxSeries series) {
        try {
            blindBoxSeriesService.update(series);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除盲盒系列
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        try {
            blindBoxSeriesService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询所有上架的盲盒系列（前台展示用）
     */
    @GetMapping("/active")
    public Result findAllActive() {
        try {
            return Result.success(blindBoxSeriesService.findAllActive());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存盲盒系列关联的商品列表
     */
    @SuppressWarnings("unchecked")
    @PostMapping("/products")
    public Result saveProducts(@RequestBody Map<String, Object> params) {
        try {
            Long seriesId = Long.parseLong(params.get("seriesId").toString());
            List<Map<String, Object>> productMaps = (List<Map<String, Object>>) params.get("products");
            List<com.blindbox.entity.BlindBoxProduct> products = new java.util.ArrayList<>();
            if (productMaps != null) {
                for (Map<String, Object> m : productMaps) {
                    com.blindbox.entity.BlindBoxProduct bp = new com.blindbox.entity.BlindBoxProduct();
                    bp.setProductId(Long.parseLong(m.get("productId").toString()));
                    bp.setProbability(new java.math.BigDecimal(m.get("probability").toString()));
                    products.add(bp);
                }
            }
            blindBoxSeriesService.saveProducts(seriesId, products);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 抽盲盒（需要支付密码验证，扣减余额，生成订单）
     */
    @PostMapping("/draw/{seriesId}")
    public Result draw(@PathVariable Long seriesId, @RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.parseLong(params.get("userId").toString());
            String payPassword = params.get("payPassword").toString();
            Long addressId = params.get("addressId") != null && !params.get("addressId").toString().isEmpty()
                    ? Long.parseLong(params.get("addressId").toString())
                    : null;
            return Result.success(blindBoxSeriesService.drawBlindBox(seriesId, userId, payPassword, addressId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
