package com.blindbox.controller;

import com.blindbox.common.Result;
import com.blindbox.entity.Address;
import com.blindbox.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 收货地址控制器
 * 处理收货地址的增删改查操作
 */
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 根据用户ID查询收货地址列表
     */
    @GetMapping("/list/{userId}")
    public Result findByUserId(@PathVariable Long userId) {
        try {
            return Result.success(addressService.findByUserId(userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询收货地址
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        try {
            return Result.success(addressService.findById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增收货地址
     */
    @PostMapping
    public Result add(@RequestBody Address address) {
        try {
            addressService.add(address);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新收货地址
     */
    @PutMapping
    public Result update(@RequestBody Address address) {
        try {
            addressService.update(address);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除收货地址
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        try {
            addressService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
