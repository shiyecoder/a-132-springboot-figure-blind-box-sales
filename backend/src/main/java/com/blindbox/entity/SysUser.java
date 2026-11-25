package com.blindbox.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 系统用户实体类
 */
@Data
public class SysUser {

    /** 主键ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 角色ID */
    private Long roleId;

    /** 账户余额 */
    private BigDecimal balance;

    /** 支付密码（6位数字） */
    private String payPassword;

    /** 状态（0-禁用，1-启用） */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 角色名称（非数据库字段，用于前端展示） */
    private String roleName;
}
