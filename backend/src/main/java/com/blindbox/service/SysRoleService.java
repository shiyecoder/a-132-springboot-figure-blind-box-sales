package com.blindbox.service;

import com.blindbox.entity.SysRole;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * 系统角色服务接口
 */
public interface SysRoleService {

    /**
     * 分页查询角色列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param roleName 角色名称（模糊搜索）
     * @return 分页结果
     */
    PageInfo<SysRole> findAll(int pageNum, int pageSize, String roleName);

    /**
     * 查询所有角色（不分页）
     * @return 角色列表
     */
    List<SysRole> findAllList();

    /**
     * 根据ID查询角色
     * @param id 角色ID
     * @return 角色信息
     */
    SysRole findById(Long id);

    /**
     * 新增角色
     * @param role 角色信息
     */
    void add(SysRole role);

    /**
     * 更新角色信息
     * @param role 角色信息
     */
    void update(SysRole role);

    /**
     * 根据ID删除角色
     * @param id 角色ID
     */
    void deleteById(Long id);

    /**
     * 为角色分配菜单权限
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 获取角色已分配的菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> getMenuIds(Long roleId);
}
