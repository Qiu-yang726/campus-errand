package com.campus.errand.vo;

import lombok.Data;

import java.util.List;

/**
 * 登录成功返回体
 */
@Data
public class LoginVO {

    private String token;

    private Long userId;

    private String realName;

    private String role;

    private Integer creditScore;

    private java.math.BigDecimal balance;

    /** 该角色可见的菜单 */
    private List<String> menus;
}
