package com.blindbox.service.impl;

import com.blindbox.entity.SysMenu;
import com.blindbox.mapper.SysMenuMapper;
import com.blindbox.mapper.SysRoleMenuMapper;
import com.blindbox.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统菜单服务实现类
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 查询所有菜单（平铺列表）
     */
    @Override
    public List<SysMenu> findAll() {
        return sysMenuMapper.selectAll();
    }

    /**
     * 查询菜单树形结构
     */
    @Override
    public List<SysMenu> findTree() {
        List<SysMenu> allMenus = sysMenuMapper.selectAll();
        return buildTree(allMenus);
    }

    /**
     * 根据ID查询菜单
     */
    @Override
    public SysMenu findById(Long id) {
        return sysMenuMapper.selectById(id);
    }

    /**
     * 新增菜单
     */
    @Override
    public void add(SysMenu menu) {
        sysMenuMapper.insert(menu);
    }

    /**
     * 更新菜单信息
     */
    @Override
    public void update(SysMenu menu) {
        sysMenuMapper.updateById(menu);
    }

    /**
     * 根据ID删除菜单
     */
    @Override
    public void deleteById(Long id) {
        sysMenuMapper.deleteById(id);
    }

    /**
     * 根据角色ID查询菜单（树形结构）
     */
    @Override
    public List<SysMenu> findByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.selectByRoleId(roleId);
        return buildTree(menus);
    }

    /**
     * 根据角色ID查询菜单ID列表
     */
    @Override
    public List<Long> findMenuIdsByRoleId(Long roleId) {
        return sysRoleMenuMapper.selectMenuIdsByRoleId(roleId);
    }

    /**
     * 将平铺的菜单列表构建为树形结构（parentId=0为根节点）
     */
    private List<SysMenu> buildTree(List<SysMenu> allMenus) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : allMenus) {
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                menu.setChildren(getChildren(menu.getId(), allMenus));
                tree.add(menu);
            }
        }
        return tree;
    }

    /**
     * 递归获取子菜单
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = new ArrayList<>();
        for (SysMenu menu : allMenus) {
            if (parentId.equals(menu.getParentId())) {
                menu.setChildren(getChildren(menu.getId(), allMenus));
                children.add(menu);
            }
        }
        return children;
    }
}
