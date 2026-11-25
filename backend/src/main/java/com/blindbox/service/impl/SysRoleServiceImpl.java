package com.blindbox.service.impl;

import com.blindbox.entity.SysRole;
import com.blindbox.entity.SysRoleMenu;
import com.blindbox.mapper.SysRoleMapper;
import com.blindbox.mapper.SysRoleMenuMapper;
import com.blindbox.service.SysRoleService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统角色服务实现类
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 分页查询角色列表
     */
    @Override
    public PageInfo<SysRole> findAll(int pageNum, int pageSize, String roleName) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = sysRoleMapper.selectAll(roleName);
        return new PageInfo<>(list);
    }

    /**
     * 查询所有角色（不分页）
     */
    @Override
    public List<SysRole> findAllList() {
        return sysRoleMapper.selectAll(null);
    }

    /**
     * 根据ID查询角色
     */
    @Override
    public SysRole findById(Long id) {
        return sysRoleMapper.selectById(id);
    }

    /**
     * 新增角色
     */
    @Override
    public void add(SysRole role) {
        sysRoleMapper.insert(role);
    }

    /**
     * 更新角色信息
     */
    @Override
    public void update(SysRole role) {
        sysRoleMapper.updateById(role);
    }

    /**
     * 根据ID删除角色
     */
    @Override
    public void deleteById(Long id) {
        sysRoleMapper.deleteById(id);
    }

    /**
     * 为角色分配菜单权限（先删除旧的关联，再插入新的关联）
     */
    @Override
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 删除旧的角色菜单关联
        sysRoleMenuMapper.deleteByRoleId(roleId);
        // 插入新的角色菜单关联
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                sysRoleMenuMapper.insert(roleMenu);
            }
        }
    }

    /**
     * 获取角色已分配的菜单ID列表
     */
    @Override
    public List<Long> getMenuIds(Long roleId) {
        return sysRoleMenuMapper.selectMenuIdsByRoleId(roleId);
    }
}
