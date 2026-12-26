package com.campus.errand.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 业务编号生成：前缀 + 日期 + 三位序号，序号由 Redis 自增保证并发下不重复
 */
@Component
public class SeqUtil {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Autowired
    private StringRedisTemplate redisTemplate;

    public String next(String prefix) {
        String day = LocalDate.now().format(DAY);
        Long seq = redisTemplate.opsForValue().increment("seq:" + prefix + ":" + day);
        if (seq != null && seq == 1L) {
            redisTemplate.expire("seq:" + prefix + ":" + day, java.time.Duration.ofDays(2));
        }
        return prefix + day + String.format("%03d", seq == null ? 1 : seq);
    }

    public String nextTaskNo() {
        return next("TK");
    }

    public String nextOrderNo() {
        return next("DD");
    }

    public String nextCertNo() {
        return next("RC");
    }
}
