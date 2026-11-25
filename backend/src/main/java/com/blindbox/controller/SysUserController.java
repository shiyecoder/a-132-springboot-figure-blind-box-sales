package com.blindbox.controller;

import com.blindbox.common.Result;
import com.blindbox.entity.SysUser;
import com.blindbox.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 系统用户控制器
 * 处理用户相关的所有请求，包括登录注册、用户管理、密码修改等
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 分页查询用户列表
     */
    @GetMapping("/page")
    public Result findAll(@RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize,
                          @RequestParam(required = false) String username) {
        try {
            return Result.success(sysUserService.findAll(pageNum, pageSize, username));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        try {
            return Result.success(sysUserService.findById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody SysUser user) {
        try {
            SysUser loginUser = sysUserService.login(user.getUsername(), user.getPassword());
            return Result.success(loginUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result register(@RequestBody SysUser user) {
        try {
            sysUserService.register(user);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员新增用户
     */
    @PostMapping
    public Result add(@RequestBody SysUser user) {
        try {
            sysUserService.add(user);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping
    public Result update(@RequestBody SysUser user) {
        try {
            sysUserService.update(user);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除用户
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        try {
            sysUserService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result updatePassword(@RequestBody Map<String, String> params) {
        try {
            Long id = Long.parseLong(params.get("id"));
            String oldPassword = params.get("oldPassword");
            String newPassword = params.get("newPassword");
            sysUserService.updatePassword(id, oldPassword, newPassword);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 统计用户总数
     */
    @GetMapping("/count")
    public Result countTotal() {
        try {
            return Result.success(sysUserService.countTotal());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 充值余额（需要支付密码验证）
     */
    @PutMapping("/recharge")
    public Result recharge(@RequestBody Map<String, String> params) {
        try {
            Long id = Long.parseLong(params.get("id"));
            java.math.BigDecimal amount = new java.math.BigDecimal(params.get("amount"));
            String payPassword = params.get("payPassword");
            sysUserService.recharge(id, amount, payPassword);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 设置支付密码
     */
    @PutMapping("/payPassword")
    public Result setPayPassword(@RequestBody Map<String, String> params) {
        try {
            Long id = Long.parseLong(params.get("id"));
            String payPassword = params.get("payPassword");
            sysUserService.setPayPassword(id, payPassword);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户余额
     */
    @GetMapping("/balance/{id}")
    public Result getBalance(@PathVariable Long id) {
        try {
            SysUser user = sysUserService.findById(id);
            if (user == null) {
                return Result.error("用户不存在");
            }
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("balance", user.getBalance());
            data.put("hasPayPassword", user.getPayPassword() != null && !user.getPayPassword().isEmpty());
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
