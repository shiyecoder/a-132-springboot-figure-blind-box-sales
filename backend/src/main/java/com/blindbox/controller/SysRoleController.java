package com.blindbox.controller;

import com.blindbox.common.Result;
import com.blindbox.entity.SysRole;
import com.blindbox.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统角色控制器
 * 处理角色管理、菜单分配等请求
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 分页查询角色列表
     */
    @GetMapping("/page")
    public Result findAll(@RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize,
                          @RequestParam(required = false) String roleName) {
        try {
            return Result.success(sysRoleService.findAll(pageNum, pageSize, roleName));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询所有角色（不分页，用于下拉选择）
     */
    @GetMapping("/list")
    public Result findAllList() {
        try {
            return Result.success(sysRoleService.findAllList());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询角色
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        try {
            return Result.success(sysRoleService.findById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增角色
     */
    @PostMapping
    public Result add(@RequestBody SysRole role) {
        try {
            sysRoleService.add(role);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新角色
     */
    @PutMapping
    public Result update(@RequestBody SysRole role) {
        try {
            sysRoleService.update(role);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除角色
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        try {
            sysRoleService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 为角色分配菜单权限
     */
    @SuppressWarnings("unchecked")
    @PostMapping("/assignMenus")
    public Result assignMenus(@RequestBody Map<String, Object> params) {
        try {
            Long roleId = Long.parseLong(params.get("roleId").toString());
            List<Long> menuIds = (List<Long>) params.get("menuIds");
            sysRoleService.assignMenus(roleId, menuIds);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取角色已分配的菜单ID列表
     */
    @GetMapping("/menuIds/{roleId}")
    public Result getMenuIds(@PathVariable Long roleId) {
        try {
            return Result.success(sysRoleService.getMenuIds(roleId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
