package com.campus.errand.service;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.errand.common.BizException;
import com.campus.errand.dto.LoginDTO;
import com.campus.errand.entity.SysOperLog;
import com.campus.errand.entity.SysUser;
import com.campus.errand.mapper.SysOperLogMapper;
import com.campus.errand.mapper.SysUserMapper;
import com.campus.errand.util.JwtUtil;
import com.campus.errand.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 认证与账号服务
 */
@Service
public class AuthService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysOperLogMapper operLogMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StringRedisTemplate redisTemplate;

    /** 生成图形验证码，键值存入 Redis，有效期 2 分钟 */
    public Map<String, String> captcha() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 20);
        String key = IdUtil.fastSimpleUUID();
        redisTemplate.opsForValue().set("captcha:" + key, captcha.getCode(), 2, TimeUnit.MINUTES);
        Map<String, String> data = new HashMap<>();
        data.put("key", key);
        data.put("image", captcha.getImageBase64Data());
        return data;
    }

    /** 登录：验证码 -> 账号密码 -> 角色一致性 -> 签发令牌 */
    public LoginVO login(LoginDTO dto, String ip) {
        String code = redisTemplate.opsForValue().get("captcha:" + dto.getCaptchaKey());
        if (code == null || !code.equalsIgnoreCase(dto.getCaptchaCode())) {
            throw new BizException("验证码错误或已过期");
        }
        String failKey = "login:fail:" + dto.getAccount();
        String failCount = redisTemplate.opsForValue().get(failKey);
        if (failCount != null && Integer.parseInt(failCount) >= 5) {
            throw new BizException("密码错误次数过多，请 10 分钟后再试");
        }
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getAccount, dto.getAccount()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            Long count = redisTemplate.opsForValue().increment(failKey);
            if (count != null && count == 1L) {
                redisTemplate.expire(failKey, 10, TimeUnit.MINUTES);
            }
            throw new BizException("账号或密码错误");
        }
        if (!user.getRole().equals(dto.getRole())) {
            throw new BizException("所选身份与账号权限不符");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException("账号已被停用，请联系管理员");
        }
        redisTemplate.delete(failKey);
        String token = jwtUtil.createToken(user.getId(), user.getRole());
        redisTemplate.opsForValue().set("token:" + token, String.valueOf(user.getId()),
                12, TimeUnit.HOURS);
        saveLog(user, ip, "用户登录", "POST");
        return buildVO(user, token);
    }

    public void logout(String token) {
        if (StrUtil.isNotBlank(token)) {
            redisTemplate.delete("token:" + token.replace("Bearer ", ""));
        }
    }

    public LoginVO buildVO(SysUser user, String token) {
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setCreditScore(user.getCreditScore());
        vo.setBalance(user.getBalance() == null ? BigDecimal.ZERO : user.getBalance());
        vo.setMenus(menusOf(user.getRole()));
        return vo;
    }

    private List<String> menusOf(String role) {
        if ("admin".equals(role)) {
            return Arrays.asList("screen", "task", "runner", "order", "review", "wallet", "user", "log");
        }
        if ("runner".equals(role)) {
            return Arrays.asList("hall", "orders", "wallet", "review", "ai", "cert");
        }
        return Arrays.asList("hall", "publish", "orders", "wallet", "review", "ai");
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = userMapper.selectById(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BizException("新密码至少 6 位");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(update);
    }

    public SysUser currentUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    private void saveLog(SysUser user, String ip, String operation, String method) {
        SysOperLog log = new SysOperLog();
        log.setUserId(user.getId());
        log.setUsername(user.getAccount());
        log.setIp(ip);
        log.setOperation(operation);
        log.setMethod(method);
        log.setCostTime(0L);
        log.setCreateTime(LocalDateTime.now());
        operLogMapper.insert(log);
    }
}
