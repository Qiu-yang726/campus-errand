package com.campus.errand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户表
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录账号（学号或工号） */
    private String account;

    /** BCrypt 加密后的密码 */
    private String password;

    private String realName;

    private String phone;

    /** student / runner / admin */
    private String role;

    private String avatar;

    /** 信用分，默认 90 */
    private Integer creditScore;

    /** 可用余额 */
    private BigDecimal balance;

    /** 冻结金额 */
    private BigDecimal frozenAmount;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
