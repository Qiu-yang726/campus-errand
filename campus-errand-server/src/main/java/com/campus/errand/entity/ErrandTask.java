package com.campus.errand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 跑腿任务表（同时作为订单主表使用）
 */
@Data
@TableName("errand_task")
public class ErrandTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String taskNo;

    /** 发布人 */
    private Long userId;

    /** 接单人，为空表示未接单 */
    private Long runnerId;

    private Long categoryId;

    private String title;

    private String description;

    private String pickupAddr;

    private String receiveAddr;

    /** 取件地点纬度，用于附近任务排序 */
    private BigDecimal pickupLat;

    /** 取件地点经度 */
    private BigDecimal pickupLng;

    private BigDecimal reward;

    private LocalDateTime deadline;

    private String contactPhone;

    private String images;

    /** 送达凭证图片 */
    private String proofImage;

    /** pending / accepted / delivering / finished / cancelled / expired */
    private String status;

    private LocalDateTime acceptTime;

    private LocalDateTime finishTime;

    private String cancelReason;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    /* ---------- 非数据库字段，列表展示用 ---------- */

    @TableField(exist = false)
    private String categoryName;

    @TableField(exist = false)
    private String publisherName;

    @TableField(exist = false)
    private String runnerName;

    @TableField(exist = false)
    private Double distance;
}
