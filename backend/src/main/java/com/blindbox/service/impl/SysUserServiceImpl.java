package com.blindbox.service.impl;

import com.blindbox.entity.SysRole;
import com.blindbox.entity.SysUser;
import com.blindbox.mapper.SysRoleMapper;
import com.blindbox.mapper.SysUserMapper;
import com.blindbox.service.SysUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 系统用户服务实现类
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    /**
     * 分页查询用户列表
     */
    @Override
    public PageInfo<SysUser> findAll(int pageNum, int pageSize, String username) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.selectAll(username);
        return new PageInfo<>(list);
    }

    /**
     * 根据ID查询用户
     */
    @Override
    public SysUser findById(Long id) {
        return sysUserMapper.selectById(id);
    }

    /**
     * 用户登录验证
     */
    @Override
    public SysUser login(String username, String password) {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("该账号已被禁用");
        }
        if (user.getRoleId() != null) {
            SysRole role = sysRoleMapper.selectById(user.getRoleId());
            if (role != null) {
                user.setRoleName(role.getRoleName());
            }
        }
        user.setPassword(null);
        user.setPayPassword(null);
        return user;
    }

    /**
     * 用户注册（默认角色为普通用户，role_id=2）
     */
    @Override
    public void register(SysUser user) {
        SysUser existUser = sysUserMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setRoleId(2L);
        if (user.getBalance() == null) {
            user.setBalance(BigDecimal.ZERO);
        }
        sysUserMapper.insert(user);
    }

    /**
     * 管理员新增用户（需检查用户名唯一性）
     */
    @Override
    public void add(SysUser user) {
        SysUser existUser = sysUserMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        if (user.getBalance() == null) {
            user.setBalance(BigDecimal.ZERO);
        }
        sysUserMapper.insert(user);
    }

    /**
     * 更新用户信息
     */
    @Override
    public void update(SysUser user) {
        sysUserMapper.updateById(user);
    }

    /**
     * 根据ID删除用户
     */
    @Override
    public void deleteById(Long id) {
        sysUserMapper.deleteById(id);
    }

    /**
     * 修改密码（需验证旧密码）
     */
    @Override
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!user.getPassword().equals(oldPassword)) {
            throw new RuntimeException("旧密码错误");
        }
        user.setPassword(newPassword);
        sysUserMapper.updateById(user);
    }

    /**
     * 统计用户总数
     */
    @Override
    public int countTotal() {
        return sysUserMapper.countTotal();
    }

    /**
     * 按日期统计最近N天每天的注册数量
     */
    @Override
    public List<Map<String, Object>> countByDate(int days) {
        return sysUserMapper.countByDate(days);
    }

    @Override
    @Transactional
    public void recharge(Long id, BigDecimal amount, String payPassword) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getPayPassword() == null || user.getPayPassword().isEmpty()) {
            throw new RuntimeException("请先设置支付密码");
        }
        if (!user.getPayPassword().equals(payPassword)) {
            throw new RuntimeException("支付密码错误");
        }
        sysUserMapper.addBalance(id, amount);
    }

    @Override
    public void setPayPassword(Long id, String payPassword) {
        if (payPassword == null || !payPassword.matches("^\\d{6}$")) {
            throw new RuntimeException("支付密码必须为6位数字");
        }
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPayPassword(payPassword);
        sysUserMapper.updateById(user);
    }

    @Override
    public boolean verifyPayPassword(Long id, String payPassword) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return payPassword != null && payPassword.equals(user.getPayPassword());
    }
}
