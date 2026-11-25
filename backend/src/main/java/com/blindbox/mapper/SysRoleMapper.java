package com.blindbox.mapper;

import com.blindbox.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统角色Mapper接口
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 查询所有角色（根据角色名称模糊搜索）
     */
    List<SysRole> selectAll(@Param("roleName") String roleName);

    /**
     * 根据ID查询角色
     */
    SysRole selectById(Long id);

    /**
     * 新增角色
     */
    int insert(SysRole role);

    /**
     * 根据ID更新角色
     */
    int updateById(SysRole role);

    /**
     * 根据ID删除角色
     */
    int deleteById(Long id);
}
