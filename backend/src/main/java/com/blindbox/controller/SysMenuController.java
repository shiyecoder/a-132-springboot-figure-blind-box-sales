package com.blindbox.controller;

import com.blindbox.common.Result;
import com.blindbox.entity.SysMenu;
import com.blindbox.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 系统菜单控制器
 * 处理菜单的增删改查及树形结构查询
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 查询所有菜单（平铺列表）
     */
    @GetMapping("/list")
    public Result findAll() {
        try {
            return Result.success(sysMenuService.findAll());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询菜单树形结构
     */
    @GetMapping("/tree")
    public Result findTree() {
        try {
            return Result.success(sysMenuService.findTree());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询菜单
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        try {
            return Result.success(sysMenuService.findById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增菜单
     */
    @PostMapping
    public Result add(@RequestBody SysMenu menu) {
        try {
            sysMenuService.add(menu);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新菜单
     */
    @PutMapping
    public Result update(@RequestBody SysMenu menu) {
        try {
            sysMenuService.update(menu);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除菜单
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        try {
            sysMenuService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据角色ID查询菜单（树形结构）
     */
    @GetMapping("/role/{roleId}")
    public Result findByRoleId(@PathVariable Long roleId) {
        try {
            return Result.success(sysMenuService.findByRoleId(roleId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
