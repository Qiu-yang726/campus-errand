package com.campus.errand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.errand.common.BizException;
import com.campus.errand.common.Result;
import com.campus.errand.dto.StatusDTO;
import com.campus.errand.dto.TaskQueryDTO;
import com.campus.errand.entity.ErrandTask;
import com.campus.errand.entity.SysUser;
import com.campus.errand.mapper.SysUserMapper;
import com.campus.errand.service.TaskService;
import com.campus.errand.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 订单接口：订单复用任务表，状态流转与轨迹查询
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private SysUserMapper userMapper;

    /** 订单分页 */
    @GetMapping("/page")
    public Result<Page<ErrandTask>> page(TaskQueryDTO query) {
        return Result.ok(taskService.page(UserContext.getUserId(), UserContext.getRole(), query));
    }

    /** 订单详情 */
    @GetMapping("/{id}")
    public Result<ErrandTask> detail(@PathVariable Long id) {
        return Result.ok(taskService.detail(id));
    }

    /** 状态时间轴 */
    @GetMapping("/{id}/track")
    public Result<Map<String, Object>> track(@PathVariable Long id) {
        return Result.ok(taskService.track(id));
    }

    /** 开始配送 / 确认送达 */
    @PutMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestBody StatusDTO dto) {
        Long platformId = null;
        SysUser admin = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query
                .LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, "admin").last("limit 1"));
        if (admin != null) {
            platformId = admin.getId();
        }
        taskService.changeStatus(id, UserContext.getUserId(), dto, platformId);
        return Result.ok();
    }
}
