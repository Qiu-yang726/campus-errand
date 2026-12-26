package com.campus.errand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.errand.common.BizException;
import com.campus.errand.dto.ReviewAddDTO;
import com.campus.errand.entity.ErrandTask;
import com.campus.errand.entity.TaskReview;
import com.campus.errand.mapper.ErrandTaskMapper;
import com.campus.errand.mapper.SysUserMapper;
import com.campus.errand.mapper.TaskReviewMapper;
import com.campus.errand.util.SensitiveUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 评价与信用分服务
 */
@Service
public class ReviewService {

    @Autowired
    private TaskReviewMapper reviewMapper;

    @Autowired
    private ErrandTaskMapper taskMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SensitiveUtil sensitiveUtil;

    /** 提交评价：订单必须已完成，同一订单同一人只能评一次，评分联动信用分 */
    @Transactional(rollbackFor = Exception.class)
    public void add(Long fromUserId, ReviewAddDTO dto) {
        ErrandTask task = taskMapper.selectById(dto.getTaskId());
        if (task == null || !"finished".equals(task.getStatus())) {
            throw new BizException("订单未完成，暂不能评价");
        }
        Long count = reviewMapper.selectCount(new LambdaQueryWrapper<TaskReview>()
                .eq(TaskReview::getTaskId, dto.getTaskId())
                .eq(TaskReview::getFromUserId, fromUserId));
        if (count != null && count > 0) {
            throw new BizException("您已评价过该订单");
        }
        String content = dto.getContent() == null ? "" : dto.getContent();
        if (content.length() > 200) {
            throw new BizException("评价内容不超过 200 字");
        }
        TaskReview review = new TaskReview();
        review.setTaskId(dto.getTaskId());
        review.setFromUserId(fromUserId);
        review.setToUserId(dto.getToUserId());
        review.setScore(dto.getScore());
        review.setContent(sensitiveUtil.filter(content));
        reviewMapper.insert(review);
        updateCredit(dto.getToUserId(), dto.getScore());
    }

    /** 信用分规则：5 星 +2，4 星 +1，3 星不变，2 星 -2，1 星 -4 */
    public void updateCredit(Long userId, BigDecimal score) {
        int delta;
        if (score.compareTo(new BigDecimal("4.5")) >= 0) {
            delta = 2;
        } else if (score.compareTo(new BigDecimal("3.5")) >= 0) {
            delta = 1;
        } else if (score.compareTo(new BigDecimal("2.5")) >= 0) {
            delta = 0;
        } else if (score.compareTo(new BigDecimal("1.5")) >= 0) {
            delta = -2;
        } else {
            delta = -4;
        }
        if (delta != 0) {
            userMapper.addCredit(userId, delta);
        }
    }

    public Page<TaskReview> page(int pageNum, int pageSize, Long taskId) {
        LambdaQueryWrapper<TaskReview> w = new LambdaQueryWrapper<TaskReview>()
                .orderByDesc(TaskReview::getCreateTime);
        if (taskId != null) {
            w.eq(TaskReview::getTaskId, taskId);
        }
        return reviewMapper.selectPage(new Page<>(pageNum, pageSize), w);
    }

    public void reply(Long reviewId, Long userId, String reply) {
        TaskReview review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BizException("评价不存在");
        }
        if (!review.getToUserId().equals(userId)) {
            throw new BizException("只能回复别人给自己的评价");
        }
        if (review.getReply() != null && !review.getReply().isEmpty()) {
            throw new BizException("该评价已回复过");
        }
        review.setReply(sensitiveUtil.filter(reply));
        reviewMapper.updateById(review);
    }

    /** 跑腿员平均分（最近 20 条） */
    public BigDecimal avgScore(Long userId) {
        java.util.List<TaskReview> list = reviewMapper.selectList(new LambdaQueryWrapper<TaskReview>()
                .eq(TaskReview::getToUserId, userId)
                .orderByDesc(TaskReview::getCreateTime)
                .last("limit 20"));
        if (list.isEmpty()) {
            return new BigDecimal("5.0");
        }
        BigDecimal sum = list.stream().map(TaskReview::getScore).reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(new BigDecimal(list.size()), 1, java.math.RoundingMode.HALF_UP);
    }
}
