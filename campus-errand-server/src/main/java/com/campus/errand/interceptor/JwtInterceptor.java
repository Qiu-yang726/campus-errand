package com.campus.errand.interceptor;

import cn.hutool.core.util.StrUtil;
import com.campus.errand.common.BizException;
import com.campus.errand.util.JwtUtil;
import com.campus.errand.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录拦截器：校验 JWT 令牌并把用户身份放入线程上下文
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = request.getHeader("Authorization");
        if (StrUtil.isBlank(token)) {
            throw new BizException(401, "未登录，请先登录");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = jwtUtil.parseUserId(token);
        if (userId == null) {
            throw new BizException(401, "登录已过期，请重新登录");
        }
        if (Boolean.FALSE.equals(redisTemplate.hasKey("token:" + token))) {
            throw new BizException(401, "登录已失效，请重新登录");
        }
        UserContext.set(userId, jwtUtil.parseRole(token));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
