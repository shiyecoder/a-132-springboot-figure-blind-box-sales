package com.blindbox.mapper;

import com.blindbox.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 系统菜单Mapper接口
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 查询所有菜单
     */
    List<SysMenu> selectAll();

    /**
     * 根据ID查询菜单
     */
    SysMenu selectById(Long id);

    /**
     * 新增菜单
     */
    int insert(SysMenu menu);

    /**
     * 根据ID更新菜单
     */
    int updateById(SysMenu menu);

    /**
     * 根据ID删除菜单
     */
    int deleteById(Long id);

    /**
     * 根据角色ID查询关联菜单（通过角色菜单关联表）
     */
    List<SysMenu> selectByRoleId(Long roleId);
}
