package com.campus.errand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 任务分类表
 */
@Data
@TableName("task_category")
public class TaskCategory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 参考价 */
    private BigDecimal basePrice;

    /** 计价单位 */
    private String priceUnit;

    private Integer sortOrder;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
