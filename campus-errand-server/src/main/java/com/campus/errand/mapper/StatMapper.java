package com.campus.errand.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 数据大屏统计查询，SQL 写在 resources/mapper/StatMapper.xml
 */
public interface StatMapper {

    Long countByDay(@Param("day") String day);

    java.math.BigDecimal sumAmountByDay(@Param("day") String day);

    Long countOnlineRunner(@Param("day") String day);

    Long countAiSession(@Param("day") String day);

    Long countPending();

    Double avgAcceptMinutes(@Param("day") String day);

    List<Map<String, Object>> hourStat(@Param("day") String day);

    List<Map<String, Object>> categoryStat(@Param("day") String day);

    List<Map<String, Object>> runnerRank(@Param("limit") int limit);

    List<Map<String, Object>> trend(@Param("days") int days);

    List<Map<String, Object>> statusDist();
}
