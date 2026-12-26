package com.campus.errand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.errand.entity.ErrandTask;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 跑腿任务数据访问
 */
public interface ErrandTaskMapper extends BaseMapper<ErrandTask> {

    /** 抢单：带状态条件的更新，影响行数为 1 才算成功，天然防并发重复接单 */
    @Update("update errand_task set status = 'accepted', runner_id = #{runnerId}, accept_time = now() "
            + "where id = #{taskId} and status = 'pending' and runner_id is null and deleted = 0")
    int acceptTask(@Param("taskId") Long taskId, @Param("runnerId") Long runnerId);

    @Update("update errand_task set status = #{status} where id = #{id} and deleted = 0")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Update("update errand_task set status = 'finished', finish_time = now(), proof_image = #{proof} "
            + "where id = #{id} and deleted = 0")
    int finish(@Param("id") Long id, @Param("proof") String proof);

    @Update("update errand_task set status = 'cancelled', cancel_reason = #{reason} where id = #{id} and deleted = 0")
    int cancel(@Param("id") Long id, @Param("reason") String reason);

    /** 跑腿员进行中的订单数 */
    @Select("select count(*) from errand_task where runner_id = #{runnerId} "
            + "and status in ('accepted','delivering') and deleted = 0")
    Long countRunning(@Param("runnerId") Long runnerId);

    /** 待接单且已过截止时间的任务，供定时任务释放 */
    @Select("select * from errand_task where status in ('pending','accepted','delivering') "
            + "and deadline < now() and deleted = 0 limit 200")
    List<ErrandTask> listExpired();

    /** 附近任务粗筛：先按经纬度矩形范围过滤 */
    @Select("select * from errand_task where status = 'pending' and deleted = 0 "
            + "and pickup_lat between #{minLat} and #{maxLat} "
            + "and pickup_lng between #{minLng} and #{maxLng} limit 100")
    List<ErrandTask> listByBox(@Param("minLat") double minLat, @Param("maxLat") double maxLat,
                               @Param("minLng") double minLng, @Param("maxLng") double maxLng);
}
