package com.campus.errand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.errand.common.Result;
import com.campus.errand.dto.TaskPublishDTO;
import com.campus.errand.dto.TaskQueryDTO;
import com.campus.errand.entity.ErrandTask;
import com.campus.errand.service.TaskService;
import com.campus.errand.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 跑腿任务接口
 */
@RestController
@RequestMapping("/api/task")
public class TaskController {

    @Autowired
    private TaskService taskService;

    /** 发布任务 */
    @PostMapping
    public Result<Map<String, Object>> publish(@RequestBody @Valid TaskPublishDTO dto) {
        Long id = taskService.publish(UserContext.getUserId(), dto);
        return Result.ok(java.util.Collections.singletonMap("id", id));
    }

    /** 任务分页：接单大厅与我的任务共用 */
    @GetMapping("/page")
    public Result<Page<ErrandTask>> page(TaskQueryDTO query) {
        return Result.ok(taskService.page(UserContext.getUserId(), UserContext.getRole(), query));
    }

    /** 任务详情 */
    @GetMapping("/{id}")
    public Result<ErrandTask> detail(@PathVariable Long id) {
        return Result.ok(taskService.detail(id));
    }

    /** 附近任务 */
    @GetMapping("/nearby")
    public Result<List<ErrandTask>> nearby(@RequestParam double latitude,
                                           @RequestParam double longitude,
                                           @RequestParam(defaultValue = "2000") int radius) {
        return Result.ok(taskService.nearby(latitude, longitude, radius));
    }

    /** 取消任务 */
    @PutMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String reason = body == null ? null : body.get("cancelReason");
        taskService.cancel(id, UserContext.getUserId(), reason);
        return Result.ok();
    }

    /** 抢单 */
    @PutMapping("/accept/{id}")
    public Result<Void> accept(@PathVariable Long id) {
        taskService.accept(id, UserContext.getUserId());
        return Result.ok();
    }
}
