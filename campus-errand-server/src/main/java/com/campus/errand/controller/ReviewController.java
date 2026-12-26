package com.campus.errand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.errand.common.Result;
import com.campus.errand.dto.ReviewAddDTO;
import com.campus.errand.entity.TaskReview;
import com.campus.errand.service.ReviewService;
import com.campus.errand.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 评价接口
 */
@RestController
@RequestMapping("/api/review")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /** 提交评价 */
    @PostMapping
    public Result<Void> add(@RequestBody @Valid ReviewAddDTO dto) {
        reviewService.add(UserContext.getUserId(), dto);
        return Result.ok();
    }

    /** 评价列表 */
    @GetMapping("/page")
    public Result<Page<TaskReview>> page(@RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int pageSize,
                                         @RequestParam(required = false) Long taskId) {
        return Result.ok(reviewService.page(pageNum, pageSize, taskId));
    }

    /** 回复评价 */
    @PutMapping("/reply/{id}")
    public Result<Void> reply(@PathVariable Long id, @RequestBody Map<String, String> body) {
        reviewService.reply(id, UserContext.getUserId(), body.get("reply"));
        return Result.ok();
    }

    /** 我的平均分 */
    @GetMapping("/avg")
    public Result<Map<String, Object>> avg() {
        Long userId = UserContext.getUserId();
        return Result.ok(java.util.Collections.singletonMap("avgScore",
                reviewService.avgScore(userId)));
    }
}
