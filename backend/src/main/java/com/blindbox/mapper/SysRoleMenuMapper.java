package com.blindbox.mapper;

import com.blindbox.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 角色菜单关联Mapper接口
 */
@Mapper
public interface SysRoleMenuMapper {

    /**
     * 新增角色菜单关联
     */
    int insert(SysRoleMenu roleMenu);

    /**
     * 根据角色ID删除关联记录
     */
    int deleteByRoleId(Long roleId);

    /**
     * 根据角色ID查询关联的菜单ID列表
     */
    List<Long> selectMenuIdsByRoleId(Long roleId);
}
