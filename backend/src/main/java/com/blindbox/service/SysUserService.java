package com.blindbox.service;

import com.blindbox.entity.SysUser;
import com.github.pagehelper.PageInfo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 系统用户服务接口
 */
public interface SysUserService {

    /**
     * 分页查询用户列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param username 用户名（模糊搜索）
     * @return 分页结果
     */
    PageInfo<SysUser> findAll(int pageNum, int pageSize, String username);

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    SysUser findById(Long id);

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功的用户信息（含角色信息）
     */
    SysUser login(String username, String password);

    /**
     * 用户注册
     * @param user 用户信息
     */
    void register(SysUser user);

    /**
     * 管理员新增用户
     * @param user 用户信息
     */
    void add(SysUser user);

    /**
     * 更新用户信息
     * @param user 用户信息
     */
    void update(SysUser user);

    /**
     * 根据ID删除用户
     * @param id 用户ID
     */
    void deleteById(Long id);

    /**
     * 修改密码
     * @param id 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 统计用户总数
     * @return 用户总数
     */
    int countTotal();

    /**
     * 按日期统计最近N天每天的注册数量
     * @param days 天数
     * @return 统计结果
     */
    List<Map<String, Object>> countByDate(int days);

    /**
     * 充值余额
     */
    void recharge(Long id, BigDecimal amount, String payPassword);

    /**
     * 设置/修改支付密码
     */
    void setPayPassword(Long id, String payPassword);

    /**
     * 校验支付密码
     */
    boolean verifyPayPassword(Long id, String payPassword);
}
