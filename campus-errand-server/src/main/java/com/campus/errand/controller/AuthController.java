package com.campus.errand.controller;

import com.campus.errand.common.Result;
import com.campus.errand.dto.LoginDTO;
import com.campus.errand.dto.RegisterDTO;
import com.campus.errand.entity.SysUser;
import com.campus.errand.service.AuthService;
import com.campus.errand.util.UserContext;
import com.campus.errand.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

/**
 * 认证接口
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /** 获取图形验证码 */
    @GetMapping("/captcha")
    public Result<Map<String, String>> captcha() {
        return Result.ok(authService.captcha());
    }

    /** 登录 */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto, HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        return Result.ok(authService.login(dto, ip));
    }

    /** 注册账号并自动登录 */
    @PostMapping("/register")
    public Result<LoginVO> register(@RequestBody @Valid RegisterDTO dto, HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        return Result.ok(authService.register(dto, ip));
    }

    /** 退出登录 */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        authService.logout(token);
        return Result.ok();
    }

    /** 当前登录用户信息 */
    @GetMapping("/me")
    public Result<SysUser> me() {
        return Result.ok(authService.currentUser(UserContext.getUserId()));
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, String> body) {
        authService.changePassword(UserContext.getUserId(),
                body.get("oldPassword"), body.get("newPassword"));
        return Result.ok();
    }
}
