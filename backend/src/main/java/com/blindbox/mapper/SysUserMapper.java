package com.blindbox.mapper;

import com.blindbox.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 系统用户Mapper接口
 */
@Mapper
public interface SysUserMapper {

    /**
     * 查询所有用户（根据用户名模糊搜索）
     */
    List<SysUser> selectAll(@Param("username") String username);

    /**
     * 根据ID查询用户
     */
    SysUser selectById(Long id);

    /**
     * 根据用户名查询用户
     */
    SysUser selectByUsername(String username);

    /**
     * 新增用户
     */
    int insert(SysUser user);

    /**
     * 根据ID更新用户
     */
    int updateById(SysUser user);

    /**
     * 根据ID删除用户
     */
    int deleteById(Long id);

    /**
     * 统计用户总数
     */
    int countTotal();

    /**
     * 按日期统计最近N天每天的注册数量
     */
    List<Map<String, Object>> countByDate(@Param("days") int days);

    /**
     * 扣减用户余额（带余额校验，返回受影响行数）
     */
    int deductBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);

    /**
     * 增加用户余额
     */
    int addBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);
}
