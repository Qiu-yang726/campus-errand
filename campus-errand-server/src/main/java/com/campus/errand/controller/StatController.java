package com.campus.errand.controller;

import com.campus.errand.common.Result;
import com.campus.errand.mapper.StatMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 数据统计大屏接口，30 秒 Redis 缓存
 */
@RestController
@RequestMapping("/api/stat")
public class StatController {

    @Autowired
    private StatMapper statMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(@RequestParam(required = false) String date) {
        String day = (date == null || date.isEmpty()) ? LocalDate.now().toString() : date;
        String key = "stat:overview:" + day;
        String cache = redisTemplate.opsForValue().get(key);
        if (cache != null) {
            return Result.ok(cn.hutool.json.JSONUtil.parseObj(cache));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("orderCount", statMapper.countByDay(day));
        data.put("amount", statMapper.sumAmountByDay(day));
        data.put("runnerOnline", statMapper.countOnlineRunner(day));
        data.put("aiCount", statMapper.countAiSession(day));
        data.put("pendingCount", statMapper.countPending());
        data.put("avgAcceptMinutes", statMapper.avgAcceptMinutes(day));
        data.put("hourStat", statMapper.hourStat(day));
        data.put("categoryStat", statMapper.categoryStat(day));
        data.put("rank", statMapper.runnerRank(8));
        data.put("trend", statMapper.trend(7));
        data.put("statusDist", statMapper.statusDist());
        redisTemplate.opsForValue().set(key, cn.hutool.json.JSONUtil.toJsonStr(data),
                30, TimeUnit.SECONDS);
        return Result.ok(data);
    }
}
