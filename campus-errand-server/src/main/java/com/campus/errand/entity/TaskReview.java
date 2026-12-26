package com.campus.errand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评价记录表
 */
@Data
@TableName("task_review")
public class TaskReview {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private Long fromUserId;

    private Long toUserId;

    /** 1.0 - 5.0 */
    private BigDecimal score;

    private String content;

    private String reply;

    private LocalDateTime createTime;
}
