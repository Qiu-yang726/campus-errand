package com.campus.errand.dto;

import lombok.Data;

/**
 * 任务分页查询条件
 */
@Data
public class TaskQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    /** 任务编号或标题关键字 */
    private String keyword;

    private Long categoryId;

    private String pickupAddr;

    /** pending / accepted / delivering / finished / cancelled / expired */
    private String status;

    /** mine：只看我发布的；taken：只看我接的 */
    private String scope;
}
